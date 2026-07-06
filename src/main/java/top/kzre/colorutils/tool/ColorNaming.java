package top.kzre.colorutils.tool;

import top.kzre.colorutils.Distance;
import top.kzre.colorutils.color.Lab;

import java.util.HashMap;
import java.util.Map;

/**
 * 颜色名称解析：W3C CSS 颜色名（float 精度）。
 * 使用 CIEDE2000 色差寻找最接近的命名颜色。
 */
public final class ColorNaming {

    private ColorNaming() {}

    // ── 内置 W3C 颜色表（sRGB 浮点 0..1，float 精度） ───────
    private static final Map<String, float[]> NAMED_COLORS = new HashMap<>();

    static {
        NAMED_COLORS.put("aliceblue",            new float[]{0.941f, 0.973f, 0.988f});
        NAMED_COLORS.put("antiquewhite",         new float[]{0.980f, 0.922f, 0.843f});
        NAMED_COLORS.put("aqua",                 new float[]{0.0f,   1.0f,   1.0f  });
        NAMED_COLORS.put("aquamarine",           new float[]{0.498f, 1.0f,   0.831f});
        NAMED_COLORS.put("azure",                new float[]{0.941f, 1.0f,   1.0f  });
        NAMED_COLORS.put("beige",                new float[]{0.961f, 0.961f, 0.863f});
        NAMED_COLORS.put("bisque",               new float[]{1.0f,   0.894f, 0.769f});
        NAMED_COLORS.put("black",                new float[]{0.0f,   0.0f,   0.0f  });
        NAMED_COLORS.put("blanchedalmond",       new float[]{1.0f,   0.922f, 0.804f});
        NAMED_COLORS.put("blue",                 new float[]{0.0f,   0.0f,   1.0f  });
        NAMED_COLORS.put("blueviolet",           new float[]{0.541f, 0.169f, 0.886f});
        NAMED_COLORS.put("brown",                new float[]{0.647f, 0.165f, 0.165f});
        NAMED_COLORS.put("burlywood",            new float[]{0.871f, 0.722f, 0.529f});
        NAMED_COLORS.put("cadetblue",            new float[]{0.373f, 0.620f, 0.627f});
        NAMED_COLORS.put("chartreuse",           new float[]{0.498f, 1.0f,   0.0f  });
        NAMED_COLORS.put("chocolate",            new float[]{0.824f, 0.412f, 0.118f});
        NAMED_COLORS.put("coral",                new float[]{1.0f,   0.498f, 0.314f});
        NAMED_COLORS.put("cornflowerblue",       new float[]{0.392f, 0.584f, 0.929f});
        NAMED_COLORS.put("cornsilk",             new float[]{1.0f,   0.973f, 0.863f});
        NAMED_COLORS.put("crimson",              new float[]{0.863f, 0.078f, 0.235f});
        NAMED_COLORS.put("cyan",                 new float[]{0.0f,   1.0f,   1.0f  });
        NAMED_COLORS.put("darkblue",             new float[]{0.0f,   0.0f,   0.545f});
        NAMED_COLORS.put("darkcyan",             new float[]{0.0f,   0.545f, 0.545f});
        NAMED_COLORS.put("darkgoldenrod",        new float[]{0.722f, 0.525f, 0.043f});
        NAMED_COLORS.put("darkgray",             new float[]{0.663f, 0.663f, 0.663f});
        NAMED_COLORS.put("darkgreen",            new float[]{0.0f,   0.392f, 0.0f  });
        NAMED_COLORS.put("darkkhaki",            new float[]{0.741f, 0.718f, 0.420f});
        NAMED_COLORS.put("darkmagenta",          new float[]{0.545f, 0.0f,   0.545f});
        NAMED_COLORS.put("darkolivegreen",       new float[]{0.333f, 0.420f, 0.184f});
        NAMED_COLORS.put("darkorange",           new float[]{1.0f,   0.549f, 0.0f  });
        NAMED_COLORS.put("darkorchid",           new float[]{0.6f,   0.196f, 0.8f  });
        NAMED_COLORS.put("darkred",              new float[]{0.545f, 0.0f,   0.0f  });
        NAMED_COLORS.put("darksalmon",           new float[]{0.914f, 0.588f, 0.478f});
        NAMED_COLORS.put("darkseagreen",         new float[]{0.561f, 0.737f, 0.561f});
        NAMED_COLORS.put("darkslateblue",        new float[]{0.282f, 0.239f, 0.545f});
        NAMED_COLORS.put("darkslategray",        new float[]{0.184f, 0.310f, 0.310f});
        NAMED_COLORS.put("darkturquoise",        new float[]{0.0f,   0.808f, 0.820f});
        NAMED_COLORS.put("darkviolet",           new float[]{0.580f, 0.0f,   0.827f});
        NAMED_COLORS.put("deeppink",             new float[]{1.0f,   0.078f, 0.576f});
        NAMED_COLORS.put("deepskyblue",          new float[]{0.0f,   0.749f, 1.0f  });
        NAMED_COLORS.put("dimgray",              new float[]{0.412f, 0.412f, 0.412f});
        NAMED_COLORS.put("dodgerblue",           new float[]{0.118f, 0.565f, 1.0f  });
        NAMED_COLORS.put("firebrick",            new float[]{0.698f, 0.133f, 0.133f});
        NAMED_COLORS.put("floralwhite",          new float[]{1.0f,   0.980f, 0.941f});
        NAMED_COLORS.put("forestgreen",          new float[]{0.133f, 0.545f, 0.133f});
        NAMED_COLORS.put("fuchsia",              new float[]{1.0f,   0.0f,   1.0f  });
        NAMED_COLORS.put("gainsboro",            new float[]{0.863f, 0.863f, 0.863f});
        NAMED_COLORS.put("ghostwhite",           new float[]{0.973f, 0.973f, 1.0f  });
        NAMED_COLORS.put("gold",                 new float[]{1.0f,   0.843f, 0.0f  });
        NAMED_COLORS.put("goldenrod",            new float[]{0.855f, 0.647f, 0.125f});
        NAMED_COLORS.put("gray",                 new float[]{0.502f, 0.502f, 0.502f});
        NAMED_COLORS.put("green",                new float[]{0.0f,   0.502f, 0.0f  });
        NAMED_COLORS.put("greenyellow",          new float[]{0.678f, 1.0f,   0.184f});
        NAMED_COLORS.put("honeydew",             new float[]{0.941f, 1.0f,   0.941f});
        NAMED_COLORS.put("hotpink",              new float[]{1.0f,   0.412f, 0.706f});
        NAMED_COLORS.put("indianred",            new float[]{0.804f, 0.361f, 0.361f});
        NAMED_COLORS.put("indigo",               new float[]{0.294f, 0.0f,   0.510f});
        NAMED_COLORS.put("ivory",                new float[]{1.0f,   1.0f,   0.941f});
        NAMED_COLORS.put("khaki",                new float[]{0.941f, 0.902f, 0.549f});
        NAMED_COLORS.put("lavender",             new float[]{0.902f, 0.902f, 0.980f});
        NAMED_COLORS.put("lavenderblush",        new float[]{1.0f,   0.941f, 0.961f});
        NAMED_COLORS.put("lawngreen",            new float[]{0.486f, 0.988f, 0.0f  });
        NAMED_COLORS.put("lemonchiffon",         new float[]{1.0f,   0.980f, 0.804f});
        NAMED_COLORS.put("lightblue",            new float[]{0.678f, 0.847f, 0.902f});
        NAMED_COLORS.put("lightcoral",           new float[]{0.941f, 0.502f, 0.502f});
        NAMED_COLORS.put("lightcyan",            new float[]{0.878f, 1.0f,   1.0f  });
        NAMED_COLORS.put("lightgoldenrodyellow", new float[]{0.980f, 0.980f, 0.824f});
        NAMED_COLORS.put("lightgray",            new float[]{0.827f, 0.827f, 0.827f});
        NAMED_COLORS.put("lightgreen",           new float[]{0.565f, 0.933f, 0.565f});
        NAMED_COLORS.put("lightpink",            new float[]{1.0f,   0.714f, 0.757f});
        NAMED_COLORS.put("lightsalmon",          new float[]{1.0f,   0.627f, 0.478f});
        NAMED_COLORS.put("lightseagreen",        new float[]{0.125f, 0.698f, 0.667f});
        NAMED_COLORS.put("lightskyblue",         new float[]{0.529f, 0.808f, 0.980f});
        NAMED_COLORS.put("lightslategray",       new float[]{0.467f, 0.533f, 0.6f  });
        NAMED_COLORS.put("lightsteelblue",       new float[]{0.690f, 0.769f, 0.871f});
        NAMED_COLORS.put("lightyellow",          new float[]{1.0f,   1.0f,   0.878f});
        NAMED_COLORS.put("lime",                 new float[]{0.0f,   1.0f,   0.0f  });
        NAMED_COLORS.put("limegreen",            new float[]{0.196f, 0.804f, 0.196f});
        NAMED_COLORS.put("linen",                new float[]{0.980f, 0.941f, 0.902f});
        NAMED_COLORS.put("magenta",              new float[]{1.0f,   0.0f,   1.0f  });
        NAMED_COLORS.put("maroon",               new float[]{0.502f, 0.0f,   0.0f  });
        NAMED_COLORS.put("mediumaquamarine",     new float[]{0.4f,   0.804f, 0.667f});
        NAMED_COLORS.put("mediumblue",           new float[]{0.0f,   0.0f,   0.804f});
        NAMED_COLORS.put("mediumorchid",         new float[]{0.729f, 0.333f, 0.827f});
        NAMED_COLORS.put("mediumpurple",         new float[]{0.576f, 0.439f, 0.859f});
        NAMED_COLORS.put("mediumseagreen",       new float[]{0.235f, 0.702f, 0.443f});
        NAMED_COLORS.put("mediumslateblue",      new float[]{0.482f, 0.408f, 0.933f});
        NAMED_COLORS.put("mediumspringgreen",    new float[]{0.0f,   0.980f, 0.604f});
        NAMED_COLORS.put("mediumturquoise",      new float[]{0.282f, 0.820f, 0.8f  });
        NAMED_COLORS.put("mediumvioletred",      new float[]{0.780f, 0.082f, 0.522f});
        NAMED_COLORS.put("midnightblue",         new float[]{0.098f, 0.098f, 0.439f});
        NAMED_COLORS.put("mintcream",            new float[]{0.961f, 1.0f,   0.980f});
        NAMED_COLORS.put("mistyrose",            new float[]{1.0f,   0.894f, 0.882f});
        NAMED_COLORS.put("moccasin",             new float[]{1.0f,   0.894f, 0.710f});
        NAMED_COLORS.put("navajowhite",          new float[]{1.0f,   0.871f, 0.678f});
        NAMED_COLORS.put("navy",                 new float[]{0.0f,   0.0f,   0.502f});
        NAMED_COLORS.put("oldlace",              new float[]{0.992f, 0.961f, 0.902f});
        NAMED_COLORS.put("olive",                new float[]{0.502f, 0.502f, 0.0f  });
        NAMED_COLORS.put("olivedrab",            new float[]{0.420f, 0.557f, 0.137f});
        NAMED_COLORS.put("orange",               new float[]{1.0f,   0.647f, 0.0f  });
        NAMED_COLORS.put("orangered",            new float[]{1.0f,   0.271f, 0.0f  });
        NAMED_COLORS.put("orchid",               new float[]{0.855f, 0.439f, 0.839f});
        NAMED_COLORS.put("palegoldenrod",        new float[]{0.933f, 0.910f, 0.667f});
        NAMED_COLORS.put("palegreen",            new float[]{0.596f, 0.984f, 0.596f});
        NAMED_COLORS.put("paleturquoise",        new float[]{0.686f, 0.933f, 0.933f});
        NAMED_COLORS.put("palevioletred",        new float[]{0.859f, 0.439f, 0.576f});
        NAMED_COLORS.put("papayawhip",           new float[]{1.0f,   0.937f, 0.835f});
        NAMED_COLORS.put("peachpuff",            new float[]{1.0f,   0.855f, 0.725f});
        NAMED_COLORS.put("peru",                 new float[]{0.804f, 0.522f, 0.247f});
        NAMED_COLORS.put("pink",                 new float[]{1.0f,   0.753f, 0.796f});
        NAMED_COLORS.put("plum",                 new float[]{0.867f, 0.627f, 0.867f});
        NAMED_COLORS.put("powderblue",           new float[]{0.690f, 0.878f, 0.902f});
        NAMED_COLORS.put("purple",               new float[]{0.502f, 0.0f,   0.502f});
        NAMED_COLORS.put("rebeccapurple",        new float[]{0.4f,   0.2f,   0.6f  });
        NAMED_COLORS.put("red",                  new float[]{1.0f,   0.0f,   0.0f  });
        NAMED_COLORS.put("rosybrown",            new float[]{0.737f, 0.561f, 0.561f});
        NAMED_COLORS.put("royalblue",            new float[]{0.255f, 0.412f, 0.882f});
        NAMED_COLORS.put("saddlebrown",          new float[]{0.545f, 0.271f, 0.075f});
        NAMED_COLORS.put("salmon",               new float[]{0.980f, 0.502f, 0.447f});
        NAMED_COLORS.put("sandybrown",           new float[]{0.957f, 0.643f, 0.376f});
        NAMED_COLORS.put("seagreen",             new float[]{0.180f, 0.545f, 0.341f});
        NAMED_COLORS.put("seashell",             new float[]{1.0f,   0.961f, 0.933f});
        NAMED_COLORS.put("sienna",               new float[]{0.627f, 0.322f, 0.176f});
        NAMED_COLORS.put("silver",               new float[]{0.753f, 0.753f, 0.753f});
        NAMED_COLORS.put("skyblue",              new float[]{0.529f, 0.808f, 0.922f});
        NAMED_COLORS.put("slateblue",            new float[]{0.416f, 0.353f, 0.804f});
        NAMED_COLORS.put("slategray",            new float[]{0.439f, 0.502f, 0.565f});
        NAMED_COLORS.put("snow",                 new float[]{1.0f,   0.980f, 0.980f});
        NAMED_COLORS.put("springgreen",          new float[]{0.0f,   1.0f,   0.498f});
        NAMED_COLORS.put("steelblue",            new float[]{0.275f, 0.510f, 0.706f});
        NAMED_COLORS.put("tan",                  new float[]{0.824f, 0.706f, 0.549f});
        NAMED_COLORS.put("teal",                 new float[]{0.0f,   0.502f, 0.502f});
        NAMED_COLORS.put("thistle",              new float[]{0.847f, 0.749f, 0.847f});
        NAMED_COLORS.put("tomato",               new float[]{1.0f,   0.388f, 0.278f});
        NAMED_COLORS.put("turquoise",            new float[]{0.251f, 0.878f, 0.816f});
        NAMED_COLORS.put("violet",               new float[]{0.933f, 0.510f, 0.933f});
        NAMED_COLORS.put("wheat",                new float[]{0.961f, 0.871f, 0.702f});
        NAMED_COLORS.put("white",                new float[]{1.0f,   1.0f,   1.0f  });
        NAMED_COLORS.put("whitesmoke",           new float[]{0.961f, 0.961f, 0.961f});
        NAMED_COLORS.put("yellow",               new float[]{1.0f,   1.0f,   0.0f  });
        NAMED_COLORS.put("yellowgreen",          new float[]{0.604f, 0.804f, 0.196f});
    }

    /**
     * 根据颜色名称返回 RGB 向量（float 精度）。
     * @param name 颜色名，忽略大小写
     * @return float[3] 分量 0..1，未找到返回 null
     */
    public static float[] lookupName(String name) {
        return NAMED_COLORS.get(name.toLowerCase());
    }

    /**
     * 返回与给定 sRGB 颜色最接近的 W3C 颜色名（使用 CIEDE2000 色差）。
     * @param rgb sRGB 颜色 [r,g,b] 0..1
     * @return 最接近的 W3C 颜色名称
     */
    public static String nearestName(float[] rgb) {
        float[] labIn = Lab.fromRgb(rgb);
        float minDist = Float.MAX_VALUE;
        String bestName = "";
        for (Map.Entry<String, float[]> entry : NAMED_COLORS.entrySet()) {
            float[] labNamed = Lab.fromRgb(entry.getValue());
            float d = Distance.deltaE2000(labIn, labNamed);
            if (d < minDist) {
                minDist = d;
                bestName = entry.getKey();
            }
        }
        return bestName;
    }
}