package reverie.plugin;

import com.sun.source.util.*;
import com.sun.tools.javac.api.*;
import com.sun.tools.javac.code.Symbol.*;
import com.sun.tools.javac.code.*;
import com.sun.tools.javac.comp.*;
import com.sun.tools.javac.model.*;
import com.sun.tools.javac.tree.JCTree.*;
import com.sun.tools.javac.tree.*;
import com.sun.tools.javac.util.*;
import com.sun.tools.javac.util.List;

import javax.tools.Diagnostic.*;
import java.util.*;
import java.util.function.*;

public class ReflectPlugin implements Plugin, TaskListener{
    public JavacTrees trees;
    public JavacTypes types;
    public JavacElements elements;
    public Attr attr;
    public Names names;
    public Symtab syms;
    public TreeMaker maker;

    public ClassSymbol fieldHandle;
    public final Map<TypeSymbol, FieldHandler> fieldHandlers = new HashMap<>();

    @Override
    public String getName(){
        return "Reflect";
    }

    @Override
    public boolean autoStart(){
        return true;
    }

    @Override
    public void init(JavacTask task, String... args){
        var ctx = ((BasicJavacTask)task).getContext();
        trees = JavacTrees.instance(ctx);
        types = JavacTypes.instance(ctx);
        elements = JavacElements.instance(ctx);
        attr = Attr.instance(ctx);
        names = Names.instance(ctx);
        syms = Symtab.instance(ctx);
        maker = TreeMaker.instance(ctx);

        task.addTaskListener(this);
    }

    @Override
    public void finished(TaskEvent e){
        switch(e.getKind()){
            case ENTER -> {
                fieldHandle = Objects.requireNonNull(elements.getTypeElement("reverie.util.reflect.FieldHandle"));
                fieldHandlers.putAll(Map.of(
                    elements.getTypeElement("reverie.util.reflect.StaticRefField"), new FieldHandler(true, FieldHandler::reference),
                    elements.getTypeElement("reverie.util.reflect.StaticBooleanField"), new FieldHandler(true, args -> syms.booleanType),
                    elements.getTypeElement("reverie.util.reflect.InstanceRefField"), new FieldHandler(false, FieldHandler::reference),
                    elements.getTypeElement("reverie.util.reflect.InstanceIntField"), new FieldHandler(false, args -> syms.intType),
                    elements.getTypeElement("reverie.util.reflect.InstanceFloatField"), new FieldHandler(false, args -> syms.floatType)
                ));
            }
            case ANALYZE -> new TreeTranslator(){
                @Override
                public void visitApply(JCMethodInvocation tree){
                    super.visitApply(tree);
                    if(!(tree.meth instanceof JCFieldAccess select)) return;

                    boolean getter = select.name.contentEquals("get"), setter = select.name.contentEquals("set");
                    if(!getter && !setter) return;

                    var recv = select.selected.type;
                    if(recv == null || recv.isErroneous()) return;

                    FieldHandler handler;
                    if((handler = fieldHandlers.get(recv.tsym)) == null) return;

                    var path = trees.getPath(e.getCompilationUnit(), tree);
                    if(path == null){
                        trees.printMessage(Kind.ERROR, "Cannot determine reflection field invocation scope", tree, e.getCompilationUnit());
                        return;
                    }

                    var scope = trees.getScope(path);
                    var env = scope.getEnv();

                    var typeArgs = recv.getTypeArguments();
                    if(typeArgs.isEmpty()){
                        trees.printMessage(Kind.ERROR, "Reflection fields must be parameterized", tree, e.getCompilationUnit());
                        return;
                    }

                    Type recvType = typeArgs.get(0), fieldType;
                    JCExpression[] args;

                    if(!handler.isStatic && !isConcreteReference(recvType)){
                        trees.printMessage(Kind.ERROR, "Reflection fields' receiver type cannot be generic", tree, e.getCompilationUnit());
                        return;
                    }

                    try{
                        fieldType = handler.fieldType.apply(typeArgs);
                        args = ensureSize(tree.args, handler.isStatic ? (getter ? 0 : 1) : (getter ? 1 : 2));
                    }catch(IllegalArgumentException err){
                        trees.printMessage(Kind.ERROR, err.getMessage(), tree, e.getCompilationUnit());
                        return;
                    }

                    maker.at(tree.pos);
                    var handleReceiver = maker.TypeCast(maker.Type(recv), maker.Literal(TypeTag.BOT, null));

                    var handleField = maker.Select(handleReceiver, select.name);
                    var invokeSelect = maker.Select(
                        handleField,
                        names.fromString("invokeExact")
                    );

                    List<JCExpression> callArgs = List.nil();
                    JCTypeCast recvCast = null, valCast = null;

                    if(!handler.isStatic){
                        recvCast = maker.TypeCast(
                            maker.Type(recvType),
                            maker.Literal(TypeTag.BOT, null)
                        );
                        callArgs = callArgs.append(recvCast);
                    }

                    if(setter){
                        var placeholder = switch(fieldType.getTag()){
                            case BOOLEAN -> maker.Literal(false);
                            case BYTE -> maker.Literal((byte)0);
                            case SHORT -> maker.Literal((short)0);
                            case INT -> maker.Literal(0);
                            case LONG -> maker.Literal((long)0);
                            case CHAR -> maker.Literal('\0');
                            case FLOAT -> maker.Literal(0f);
                            case DOUBLE -> maker.Literal(0d);
                            default -> maker.Literal(TypeTag.BOT, null);
                        };

                        valCast = maker.TypeCast(maker.Type(fieldType), placeholder);
                        callArgs = callArgs.append(valCast);
                    }

                    var invocation = maker.Apply(List.nil(), invokeSelect, callArgs);
                    JCExpression replacement;

                    if(getter){
                        replacement = maker.TypeCast(
                            maker.Type(fieldType),
                            invocation
                        );
                        attr.attribExpr(replacement, env);
                    }else{
                        var statement = maker.Exec(invocation);
                        attr.attribStat(statement, env.dup(statement));
                        replacement = invocation;
                    }

                    handleField.selected = select.selected;
                    if(recvCast != null){
                        recvCast.expr = args[0];
                        recvCast.type = recvCast.type.baseType();
                    }

                    if(valCast != null){
                        valCast.expr = handler.isStatic ? args[0] : args[1];
                        valCast.type = valCast.type.baseType();
                    }

                    result = replacement;
                }
            }.translate(trees.getTree(e.getTypeElement()));
        }
    }

    public record FieldHandler(boolean isStatic, Function<List<Type>, Type> fieldType){
        private static Type reference(List<Type> args){
            if(args.length() != 2) throw new IllegalArgumentException("Reflection fields must be parameterized");

            var type = args.get(1);
            if(!isConcreteReference(type))
                throw new IllegalArgumentException("Reflection fields' field type must have a concrete erasure");

            return type;
        }
    }

    private static JCExpression[] ensureSize(List<JCExpression> args, int length){
        if(args.length() != length) throw new IllegalArgumentException("Wrong number of arguments");
        var out = new JCExpression[length];
        for(int i = 0; i < length; i++) out[i] = args.get(i);
        return out;
    }

    private static boolean isConcreteReference(Type type){
        return switch(type.getKind()){
            case DECLARED -> true;
            case ARRAY -> isConcreteReference(
                ((Type.ArrayType)type).elemtype
            ) || ((Type.ArrayType)type).elemtype.isPrimitive();
            default -> false;
        };
    }
}
