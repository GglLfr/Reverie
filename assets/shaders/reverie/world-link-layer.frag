in vec2 v_texCoords;

uniform sampler2D u_texture;
uniform sampler2D u_worldLink;

out vec4 fragColor;

void main(){
    vec4 linked = texture(u_worldLink, v_texCoords);
    vec4 mask = texture(u_texture, v_texCoords);
    fragColor = vec4(linked.rgb, mask.a);
}