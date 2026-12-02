in vec2 v_texCoords;

uniform sampler2D u_scene;
uniform vec2 u_camSize;

// 0 <= life <= 1; uncover from; uncover to; uncover persist
uniform vec4 u_times;
// diagonal; unused; unused; unused
uniform vec4 u_tile;

out vec4 fragColor;

vec2 tileCenter(vec2 worldPos){
    vec2 latticePos = worldPos / (u_tile.x / 2.);
    vec2 latticeSnap = round(latticePos);
    vec2 latticeRel = latticePos - latticeSnap;

    vec2 latticeCenter = latticeSnap;
    if(((int(latticeSnap.x) + int(latticeSnap.y)) & 1) == 1) {
        bool right_or_down = latticeRel.y < latticeRel.x;
        bool left_or_down = latticeRel.y < -latticeRel.x;

        float right = float(right_or_down && !left_or_down),
            up = float(!right_or_down && !left_or_down),
            left = float(!right_or_down && left_or_down),
            down = float(right_or_down && left_or_down);

        latticeCenter += vec2(right - left, up - down);
    }

    return latticeCenter * u_tile.x / 2.;
}

vec4 tileColor(vec2 worldPos, vec2 tileCenter, float a){
    vec2 rel = worldPos - tileCenter;
    return vec4(float(abs(rel.x) + abs(rel.y) <= u_tile.x * a));
}

void main(){
    vec2 worldPos = (v_texCoords - 0.5) * u_camSize;
    float furthest = length(u_camSize / 2.) + u_tile.x, persist = u_times.w * u_tile.x;
    vec2 center = tileCenter(worldPos);

    float time = clamp((u_times.x - u_times.y) / (u_times.z - u_times.y), 0., 1.);
    float uncoverRadius = -persist + time * (furthest + persist);
    float signedDst = clamp((length(center) - uncoverRadius) / persist, 0., 1.);

    vec4 scene = texture(u_scene, v_texCoords);
    vec4 tile = tileColor(worldPos, center, signedDst);

    fragColor = vec4(mix(scene.rgb, tile.rgb, tile.a), mix(scene.a, tile.a, 1. - scene.a));
}