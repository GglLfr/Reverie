package reverie.util.debug;

import arc.struct.*;
import arc.util.*;
import arc.util.Log.*;
import mindustry.ui.dialogs.*;
import reverie.util.*;
import rhino.*;

import java.io.*;
import java.lang.reflect.*;
import java.net.*;

import static mindustry.Vars.*;

public final class Debugs{
    private Debugs(){
        throw new AssertionError();
    }

    public static void init(){
        Log.level = LogLevel.debug;
        PlanetDialog.debugSelect = true;

        var loader = mods.mainLoader();
        Seq<Class<?>> classes = new Seq<>();

        try{
            var urls = Debugs.class.getClassLoader().getResources("reverie");
            while(urls.hasMoreElements()){
                var res = urls.nextElement();
                var proto = res.getProtocol();
                if(!"jar".equals(proto)) continue;

                var conn = (JarURLConnection)res.openConnection();
                try(var file = conn.getJarFile()){
                    var entries = file.entries();
                    while(entries.hasMoreElements()){
                        var entryName = entries.nextElement().getName();
                        if(entryName.startsWith("reverie") && entryName.endsWith(".class")){
                            var className = entryName.replace('/', '.').substring(0, entryName.length() - ".class".length());
                            try{
                                var type = Class.forName(className, false, loader);
                                if(Modifier.isPublic(type.getModifiers())) classes.add(type);
                            }catch(Throwable ignored){}
                        }
                    }
                }
            }
        }catch(IOException e){
            throw new RuntimeException(e);
        }

        Tasks.postOrNow(() -> {
            var scripts = mods.getScripts();
            var scope = (ImporterTopLevel)scripts.scope;

            for(var type : classes){
                var javaClass = new NativeJavaClass(scope, type);
                javaClass.setParentScope(scope);

                try{
                    scope.importClass(javaClass);
                }catch(Throwable ignored){}
            }
        });
    }
}
