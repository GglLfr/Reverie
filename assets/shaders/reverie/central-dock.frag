#define HIGHP

in vec2 v_texCoords;

uniform sampler2D u_scene;
uniform vec2 u_camSize;
uniform float u_furthest;

uniform float u_time;

out vec4 fragColor;

struct Tile{
    vec2 center, tilePos;
    float quadDst;
};

float diag(){
    return 16. + smoothstep(0.48, 1., u_time) * 8.;
}

Tile tile(vec2 worldPos){
    vec2 latticePos = worldPos / (diag() / 2.);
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

    vec2 center = latticeCenter * diag() / 2.;
    vec2 rel = worldPos - center;

    return Tile(
        center,
        latticeCenter / 2.,
        clamp((abs(rel.x) + abs(rel.y)) / (0.5 * diag()), 0., 1.)
    );
}

float time(float from, float to){
    return clamp((u_time - from) / (to - from), 0., 1.);
}

float radiusIn(Tile tile, float t, float persist){
    persist *= diag();
    float r = -persist + t * (u_furthest + persist);
    return clamp((length(tile.center) - r) / persist, 0., 1.);
}

// Ported from https://gist.github.com/983/e170a24ae8eba2cd174f.
vec3 hsvTorgb(vec3 hsv){
    vec4 K = vec4(1., 2./3., 1./3., 3.);
    vec3 p = abs(fract(hsv.xxx + K.xyz) * 6. - K.www);
    return hsv.z * mix(K.xxx, clamp(p - K.xxx, 0., 1.), hsv.y);
}

vec4 over(vec4 dst, vec4 src){
    return vec4(mix(dst.rgb, src.rgb, src.a), mix(dst.a, src.a, 1. - dst.a));
}

float fslope(float a){
    return 2. * (0.5 - abs(a - 0.5));
}

const vec3 gray[5] = vec3[](
    vec3(0.482, 0.529, 0.612),
    vec3(0.345, 0.376, 0.502),
    vec3(0.247, 0.267, 0.420),
    vec3(0.180, 0.165, 0.341),
    vec3(0.125, 0.094, 0.239)
);

// Returns a smoothened `float(tile.quadDst >= cmp)`.
float smoothCmp(Tile tile, vec2 worldPos, float cmp){
    vec2 dx = dFdx(worldPos);
    vec2 dy = dFdy(worldPos);
    vec2 normal = sign(worldPos - tile.center);

    float aa = max(
        (abs(dot(normal, dx)) + abs(dot(normal, dy))) / (0.5 * diag()),
        0.00001
    );
    return smoothstep(cmp - 0.5 * aa, cmp + 0.5 * aa, tile.quadDst);
}

vec4 tileColor(vec2 worldPos, Tile tile){
    float
        fadeIn = smoothstep(0., 0.16, u_time),
        uncoverIn = 1. - pow(1. - radiusIn(tile, pow(time(0.36, 0.72), 2.), 5.), 2.),
        flashIn = radiusIn(tile, 1. - pow(1. - time(0.12, 0.72), 2.), 10.),
        flashInnerIn = radiusIn(tile, 1. - pow(1. - time(0.12, 0.72), 2.), 4.);

    vec4 base = vec4(
        (0.36 + fslope(flashInnerIn) * (1. - 0.36)) * (
            gray[2 + int(abs(tile.tilePos.x - tile.tilePos.y)) % 3] +
            gray[int(abs(tile.tilePos.x) + abs(tile.tilePos.y)) % 3] * smoothCmp(tile, worldPos, uncoverIn - 0.12)
        ),
        1. - smoothCmp(tile, worldPos, uncoverIn)
    );

    vec4 flash = mix(
        vec4(
            hsvTorgb(vec3((abs(tile.tilePos.x) + abs(tile.tilePos.y)) / 3.5, 0.64, 1.)),
            smoothCmp(tile, worldPos, 1. - smoothstep(0., 1., fslope(flashIn)) * 0.2)
        ),
        vec4(0.),
        float(fslope(flashIn) == 0.)
    );

    vec4 final = over(base, flash);
    return vec4(final.rgb * fadeIn, final.a);
}

vec4 sceneColor(vec2 worldPos, Tile tile){
    float
        fadeIn = pow(1. - radiusIn(tile, pow(time(0.24, 0.84), 2.), 6.), 2.),
        pixelIn = 1. - pow(1. - radiusIn(tile, time(0.36, 1.), 8.), 4.),
        blockSize = 1. + pixelIn * (diag() * 4. - 1.);

    vec2 uv = worldPos / u_camSize + 0.5, size = vec2(textureSize(u_scene, 0)),
        centerUv = tile.center / u_camSize + 0.5, relativePx = (uv - centerUv) * size,
        snappedPx = floor(relativePx / blockSize + 0.5) * blockSize,
        pixelUv = centerUv + snappedPx / size;

    vec4 base = mix(
        texture(u_scene, uv),
        texture(u_scene, pixelUv),
        1. - pow(1. - pixelIn, 8.)
    );

    return vec4(base.rgb * fadeIn, base.a);
}

void main(){
    vec2 worldPos = (v_texCoords - 0.5) * u_camSize;
    worldPos += 0.5 * dFdx(worldPos);

    Tile tile = tile(worldPos);
    vec4 tileColor = tileColor(worldPos, tile);
    vec4 sceneColor = sceneColor(worldPos, tile);

    fragColor = over(sceneColor, tileColor);
}