package reverie.plugin;

import com.sun.source.util.*;
import com.sun.tools.javac.api.*;
import com.sun.tools.javac.code.Symbol.*;
import com.sun.tools.javac.code.Type.*;
import com.sun.tools.javac.comp.*;
import com.sun.tools.javac.model.*;
import com.sun.tools.javac.tree.JCTree.*;
import com.sun.tools.javac.tree.*;
import com.sun.tools.javac.util.*;

import javax.tools.Diagnostic.*;

public class ReflectPlugin implements Plugin, TaskListener{
    public JavacTrees trees;
    public JavacTypes types;
    public JavacElements elements;
    public Attr attr;
    public Names names;
    public TreeMaker maker;

    public ClassSymbol refField;
    public ClassSymbol staticRefField;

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
        maker = TreeMaker.instance(ctx);

        task.addTaskListener(this);
    }

    @Override
    public void finished(TaskEvent e){
        switch(e.getKind()){
            case ENTER -> {
                refField = elements.getTypeElement("reverie.util.reflect.RefField");
                staticRefField = elements.getTypeElement("reverie.util.reflect.StaticRefField");
            }
            case ANALYZE -> new TreeTranslator(){
                @Override
                public void visitApply(JCMethodInvocation tree){
                    super.visitApply(tree);

                    if(tree.meth instanceof JCFieldAccess select){
                        var recv = select.selected.type;
                        if(types.isSubtype(recv, types.erasure(refField.type))){
                            var path = trees.getPath(e.getCompilationUnit(), tree);
                            var scope = trees.getScope(path);
                            var env = scope.getEnv();

                            var typeArgs = recv.getTypeArguments();
                            if(typeArgs.length() != 2){
                                trees.printMessage(Kind.ERROR, "Reflection fields must be parameterized", tree, e.getCompilationUnit());
                                return;
                            }

                            var f = typeArgs.get(1);
                            if(f instanceof TypeVar){
                                trees.printMessage(Kind.ERROR, "Reflection fields cannot be used in a generic context", tree, e.getCompilationUnit());
                                return;
                            }

                            if(select.name.contentEquals("get")){
                                result = maker.at(tree.pos).TypeCast(
                                    maker.Type(f),
                                    maker.Apply(
                                        List.nil(),
                                        maker.Select(maker.Select(select.selected, select.name), names.fromString("invokeExact")),
                                        List.nil()
                                    )
                                );
                                attr.attribExpr(result, env);
                            }else if(select.name.contentEquals("set")){
                                if(tree.args.length() != 1){
                                    trees.printMessage(Kind.ERROR, "`StaticRefField#set()` must have exactly 1 argument", tree, e.getCompilationUnit());
                                    return;
                                }

                                var repl = maker.at(tree.pos).Apply(
                                    List.nil(),
                                    maker.Select(maker.Select(select.selected, select.name), names.fromString("invokeExact")),
                                    List.of(maker.TypeCast(f, tree.args.get(0)))
                                );
                                var stat = maker.at(tree.pos).Exec(repl);

                                result = repl;
                                attr.attribStat(stat, env.dup(stat));
                            }
                        }
                    }
                }
            }.translate(trees.getTree(e.getTypeElement()));
        }
    }
}
