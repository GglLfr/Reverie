package reverie.graphics.gl;

import arc.files.*;
import arc.graphics.gl.*;

import static arc.Core.*;

public class RShader extends Shader{
    public RShader(Fi vert, Fi frag){
        super(vert, frag);
    }

    public String prependVertex(){
        return "";
    }

    public String prependFragment(){
        return "";
    }

    @Override
    protected String preprocess(String source, boolean fragment){
        if(source.contains("#ifdef GL_ES")){
            throw new IllegalArgumentException("Shader contains GL_ES specific code; this should be handled by the preprocessor. Code: \n```\n" + source + "\n```");
        }

        if(source.contains("#version")){
            throw new IllegalArgumentException("Shader contains explicit version requirement; this should be handled by the preprocessor. Code: \n```\n" + source + "\n```");
        }

        //TODO in v9, Windows will use GLES 3.0 instead via ANGLE
        var version = app.isDesktop() ? "330 core" : "300 es";
        if(fragment){
            source = String.format(
                """
                    #version %s
                    #ifdef GL_ES
                        precision %s float;
                    #else
                        #define lowp
                        #define mediump
                        #define highp
                    #endif
                    
                    %s
                    %s
                    """,
                version,
                (source.contains("#define HIGHP") && !source.contains("//#define HIGHP") ? "highp" : "mediump"),
                prependFragment(),
                source.substring(prependFragmentCode.length())
            );
        }else{
            source = String.format(
                """
                    #version %s
                    #ifndef GL_ES
                        #define lowp
                        #define mediump
                        #define highp
                    #endif
                    
                    %s
                    %s
                    """,
                version,
                prependVertex(),
                source.substring(prependVertexCode.length())
            );
        }

        return source;
    }
}