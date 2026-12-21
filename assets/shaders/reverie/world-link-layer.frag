in vec2 v_texCoords;

uniform sampler2D u_texture;
uniform sampler2D u_worldLink;

out vec4 fragColor;

void main(){
    fragColor = texture(u_worldLink, v_texCoords) * texture(u_texture, v_texCoords);
}