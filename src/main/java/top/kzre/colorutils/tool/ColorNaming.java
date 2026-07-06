package top.kzre.colorutils.tool;

import top.kzre.colorutils.Distance;
import top.kzre.colorutils.color.Lab;

import java.util.HashMap;
import java.util.Map;

/**
 * 颜色名称解析：W3C CSS 颜色名。
 * 使用 CIEDE2000 色差寻找最接近的命名颜色。
 */
public final class ColorNaming {

    private ColorNaming() {}

    // ── 内置 W3C 颜色表（sRGB 浮点 0..1） ──────────────────
    private static final Map<String, double[]> NAMED_COLORS = new HashMap<>();

    static {
        NAMED_COLORS.put("aliceblue",            new double[]{0.941, 0.973, 0.988});
        NAMED_COLORS.put("antiquewhite",         new double[]{0.980, 0.922, 0.843});
        NAMED_COLORS.put("aqua",                 new double[]{0.0,   1.0,   1.0  });
        NAMED_COLORS.put("aquamarine",           new double[]{0.498, 1.0,   0.831});
        NAMED_COLORS.put("azure",                new double[]{0.941, 1.0,   1.0  });
        NAMED_COLORS.put("beige",                new double[]{0.961, 0.961, 0.863});
        NAMED_COLORS.put("bisque",               new double[]{1.0,   0.894, 0.769});
        NAMED_COLORS.put("black",                new double[]{0.0,   0.0,   0.0  });
        NAMED_COLORS.put("blanchedalmond",       new double[]{1.0,   0.922, 0.804});
        NAMED_COLORS.put("blue",                 new double[]{0.0,   0.0,   1.0  });
        NAMED_COLORS.put("blueviolet",           new double[]{0.541, 0.169, 0.886});
        NAMED_COLORS.put("brown",                new double[]{0.647, 0.165, 0.165});
        NAMED_COLORS.put("burlywood",            new double[]{0.871, 0.722, 0.529});
        NAMED_COLORS.put("cadetblue",            new double[]{0.373, 0.620, 0.627});
        NAMED_COLORS.put("chartreuse",           new double[]{0.498, 1.0,   0.0  });
        NAMED_COLORS.put("chocolate",            new double[]{0.824, 0.412, 0.118});
        NAMED_COLORS.put("coral",                new double[]{1.0,   0.498, 0.314});
        NAMED_COLORS.put("cornflowerblue",       new double[]{0.392, 0.584, 0.929});
        NAMED_COLORS.put("cornsilk",             new double[]{1.0,   0.973, 0.863});
        NAMED_COLORS.put("crimson",              new double[]{0.863, 0.078, 0.235});
        NAMED_COLORS.put("cyan",                 new double[]{0.0,   1.0,   1.0  });
        NAMED_COLORS.put("darkblue",             new double[]{0.0,   0.0,   0.545});
        NAMED_COLORS.put("darkcyan",             new double[]{0.0,   0.545, 0.545});
        NAMED_COLORS.put("darkgoldenrod",        new double[]{0.722, 0.525, 0.043});
        NAMED_COLORS.put("darkgray",             new double[]{0.663, 0.663, 0.663});
        NAMED_COLORS.put("darkgreen",            new double[]{0.0,   0.392, 0.0  });
        NAMED_COLORS.put("darkkhaki",            new double[]{0.741, 0.718, 0.420});
        NAMED_COLORS.put("darkmagenta",          new double[]{0.545, 0.0,   0.545});
        NAMED_COLORS.put("darkolivegreen",       new double[]{0.333, 0.420, 0.184});
        NAMED_COLORS.put("darkorange",           new double[]{1.0,   0.549, 0.0  });
        NAMED_COLORS.put("darkorchid",           new double[]{0.6,   0.196, 0.8  });
        NAMED_COLORS.put("darkred",              new double[]{0.545, 0.0,   0.0  });
        NAMED_COLORS.put("darksalmon",           new double[]{0.914, 0.588, 0.478});
        NAMED_COLORS.put("darkseagreen",         new double[]{0.561, 0.737, 0.561});
        NAMED_COLORS.put("darkslateblue",        new double[]{0.282, 0.239, 0.545});
        NAMED_COLORS.put("darkslategray",        new double[]{0.184, 0.310, 0.310});
        NAMED_COLORS.put("darkturquoise",        new double[]{0.0,   0.808, 0.820});
        NAMED_COLORS.put("darkviolet",           new double[]{0.580, 0.0,   0.827});
        NAMED_COLORS.put("deeppink",             new double[]{1.0,   0.078, 0.576});
        NAMED_COLORS.put("deepskyblue",          new double[]{0.0,   0.749, 1.0  });
        NAMED_COLORS.put("dimgray",              new double[]{0.412, 0.412, 0.412});
        NAMED_COLORS.put("dodgerblue",           new double[]{0.118, 0.565, 1.0  });
        NAMED_COLORS.put("firebrick",            new double[]{0.698, 0.133, 0.133});
        NAMED_COLORS.put("floralwhite",          new double[]{1.0,   0.980, 0.941});
        NAMED_COLORS.put("forestgreen",          new double[]{0.133, 0.545, 0.133});
        NAMED_COLORS.put("fuchsia",              new double[]{1.0,   0.0,   1.0  });
        NAMED_COLORS.put("gainsboro",            new double[]{0.863, 0.863, 0.863});
        NAMED_COLORS.put("ghostwhite",           new double[]{0.973, 0.973, 1.0  });
        NAMED_COLORS.put("gold",                 new double[]{1.0,   0.843, 0.0  });
        NAMED_COLORS.put("goldenrod",            new double[]{0.855, 0.647, 0.125});
        NAMED_COLORS.put("gray",                 new double[]{0.502, 0.502, 0.502});
        NAMED_COLORS.put("green",                new double[]{0.0,   0.502, 0.0  });
        NAMED_COLORS.put("greenyellow",          new double[]{0.678, 1.0,   0.184});
        NAMED_COLORS.put("honeydew",             new double[]{0.941, 1.0,   0.941});
        NAMED_COLORS.put("hotpink",              new double[]{1.0,   0.412, 0.706});
        NAMED_COLORS.put("indianred",            new double[]{0.804, 0.361, 0.361});
        NAMED_COLORS.put("indigo",               new double[]{0.294, 0.0,   0.510});
        NAMED_COLORS.put("ivory",                new double[]{1.0,   1.0,   0.941});
        NAMED_COLORS.put("khaki",                new double[]{0.941, 0.902, 0.549});
        NAMED_COLORS.put("lavender",             new double[]{0.902, 0.902, 0.980});
        NAMED_COLORS.put("lavenderblush",        new double[]{1.0,   0.941, 0.961});
        NAMED_COLORS.put("lawngreen",            new double[]{0.486, 0.988, 0.0  });
        NAMED_COLORS.put("lemonchiffon",         new double[]{1.0,   0.980, 0.804});
        NAMED_COLORS.put("lightblue",            new double[]{0.678, 0.847, 0.902});
        NAMED_COLORS.put("lightcoral",           new double[]{0.941, 0.502, 0.502});
        NAMED_COLORS.put("lightcyan",            new double[]{0.878, 1.0,   1.0  });
        NAMED_COLORS.put("lightgoldenrodyellow", new double[]{0.980, 0.980, 0.824});
        NAMED_COLORS.put("lightgray",            new double[]{0.827, 0.827, 0.827});
        NAMED_COLORS.put("lightgreen",           new double[]{0.565, 0.933, 0.565});
        NAMED_COLORS.put("lightpink",            new double[]{1.0,   0.714, 0.757});
        NAMED_COLORS.put("lightsalmon",          new double[]{1.0,   0.627, 0.478});
        NAMED_COLORS.put("lightseagreen",        new double[]{0.125, 0.698, 0.667});
        NAMED_COLORS.put("lightskyblue",         new double[]{0.529, 0.808, 0.980});
        NAMED_COLORS.put("lightslategray",       new double[]{0.467, 0.533, 0.6  });
        NAMED_COLORS.put("lightsteelblue",       new double[]{0.690, 0.769, 0.871});
        NAMED_COLORS.put("lightyellow",          new double[]{1.0,   1.0,   0.878});
        NAMED_COLORS.put("lime",                 new double[]{0.0,   1.0,   0.0  });
        NAMED_COLORS.put("limegreen",            new double[]{0.196, 0.804, 0.196});
        NAMED_COLORS.put("linen",                new double[]{0.980, 0.941, 0.902});
        NAMED_COLORS.put("magenta",              new double[]{1.0,   0.0,   1.0  });
        NAMED_COLORS.put("maroon",               new double[]{0.502, 0.0,   0.0  });
        NAMED_COLORS.put("mediumaquamarine",     new double[]{0.4,   0.804, 0.667});
        NAMED_COLORS.put("mediumblue",           new double[]{0.0,   0.0,   0.804});
        NAMED_COLORS.put("mediumorchid",         new double[]{0.729, 0.333, 0.827});
        NAMED_COLORS.put("mediumpurple",         new double[]{0.576, 0.439, 0.859});
        NAMED_COLORS.put("mediumseagreen",       new double[]{0.235, 0.702, 0.443});
        NAMED_COLORS.put("mediumslateblue",      new double[]{0.482, 0.408, 0.933});
        NAMED_COLORS.put("mediumspringgreen",    new double[]{0.0,   0.980, 0.604});
        NAMED_COLORS.put("mediumturquoise",      new double[]{0.282, 0.820, 0.8  });
        NAMED_COLORS.put("mediumvioletred",      new double[]{0.780, 0.082, 0.522});
        NAMED_COLORS.put("midnightblue",         new double[]{0.098, 0.098, 0.439});
        NAMED_COLORS.put("mintcream",            new double[]{0.961, 1.0,   0.980});
        NAMED_COLORS.put("mistyrose",            new double[]{1.0,   0.894, 0.882});
        NAMED_COLORS.put("moccasin",             new double[]{1.0,   0.894, 0.710});
        NAMED_COLORS.put("navajowhite",          new double[]{1.0,   0.871, 0.678});
        NAMED_COLORS.put("navy",                 new double[]{0.0,   0.0,   0.502});
        NAMED_COLORS.put("oldlace",              new double[]{0.992, 0.961, 0.902});
        NAMED_COLORS.put("olive",                new double[]{0.502, 0.502, 0.0  });
        NAMED_COLORS.put("olivedrab",            new double[]{0.420, 0.557, 0.137});
        NAMED_COLORS.put("orange",               new double[]{1.0,   0.647, 0.0  });
        NAMED_COLORS.put("orangered",            new double[]{1.0,   0.271, 0.0  });
        NAMED_COLORS.put("orchid",               new double[]{0.855, 0.439, 0.839});
        NAMED_COLORS.put("palegoldenrod",        new double[]{0.933, 0.910, 0.667});
        NAMED_COLORS.put("palegreen",            new double[]{0.596, 0.984, 0.596});
        NAMED_COLORS.put("paleturquoise",        new double[]{0.686, 0.933, 0.933});
        NAMED_COLORS.put("palevioletred",        new double[]{0.859, 0.439, 0.576});
        NAMED_COLORS.put("papayawhip",           new double[]{1.0,   0.937, 0.835});
        NAMED_COLORS.put("peachpuff",            new double[]{1.0,   0.855, 0.725});
        NAMED_COLORS.put("peru",                 new double[]{0.804, 0.522, 0.247});
        NAMED_COLORS.put("pink",                 new double[]{1.0,   0.753, 0.796});
        NAMED_COLORS.put("plum",                 new double[]{0.867, 0.627, 0.867});
        NAMED_COLORS.put("powderblue",           new double[]{0.690, 0.878, 0.902});
        NAMED_COLORS.put("purple",               new double[]{0.502, 0.0,   0.502});
        NAMED_COLORS.put("rebeccapurple",        new double[]{0.4,   0.2,   0.6  });
        NAMED_COLORS.put("red",                  new double[]{1.0,   0.0,   0.0  });
        NAMED_COLORS.put("rosybrown",            new double[]{0.737, 0.561, 0.561});
        NAMED_COLORS.put("royalblue",            new double[]{0.255, 0.412, 0.882});
        NAMED_COLORS.put("saddlebrown",          new double[]{0.545, 0.271, 0.075});
        NAMED_COLORS.put("salmon",               new double[]{0.980, 0.502, 0.447});
        NAMED_COLORS.put("sandybrown",           new double[]{0.957, 0.643, 0.376});
        NAMED_COLORS.put("seagreen",             new double[]{0.180, 0.545, 0.341});
        NAMED_COLORS.put("seashell",             new double[]{1.0,   0.961, 0.933});
        NAMED_COLORS.put("sienna",               new double[]{0.627, 0.322, 0.176});
        NAMED_COLORS.put("silver",               new double[]{0.753, 0.753, 0.753});
        NAMED_COLORS.put("skyblue",              new double[]{0.529, 0.808, 0.922});
        NAMED_COLORS.put("slateblue",            new double[]{0.416, 0.353, 0.804});
        NAMED_COLORS.put("slategray",            new double[]{0.439, 0.502, 0.565});
        NAMED_COLORS.put("snow",                 new double[]{1.0,   0.980, 0.980});
        NAMED_COLORS.put("springgreen",          new double[]{0.0,   1.0,   0.498});
        NAMED_COLORS.put("steelblue",            new double[]{0.275, 0.510, 0.706});
        NAMED_COLORS.put("tan",                  new double[]{0.824, 0.706, 0.549});
        NAMED_COLORS.put("teal",                 new double[]{0.0,   0.502, 0.502});
        NAMED_COLORS.put("thistle",              new double[]{0.847, 0.749, 0.847});
        NAMED_COLORS.put("tomato",               new double[]{1.0,   0.388, 0.278});
        NAMED_COLORS.put("turquoise",            new double[]{0.251, 0.878, 0.816});
        NAMED_COLORS.put("violet",               new double[]{0.933, 0.510, 0.933});
        NAMED_COLORS.put("wheat",                new double[]{0.961, 0.871, 0.702});
        NAMED_COLORS.put("white",                new double[]{1.0,   1.0,   1.0  });
        NAMED_COLORS.put("whitesmoke",           new double[]{0.961, 0.961, 0.961});
        NAMED_COLORS.put("yellow",               new double[]{1.0,   1.0,   0.0  });
        NAMED_COLORS.put("yellowgreen",          new double[]{0.604, 0.804, 0.196});
    }

    /**
     * 根据颜色名称字符串（忽略大小写）返回 RGB 向量 [r, g, b]。
     * @param name 颜色名，如 "red", "DarkGray"
     * @return RGB 数组，0..1，若未找到返回 null
     */
    public static double[] lookupName(String name) {
        return NAMED_COLORS.get(name.toLowerCase());
    }

    /**
     * 返回与给定 RGB 颜色最接近的 W3C 颜色名（使用 CIEDE2000 色差）。
     * @param rgb sRGB 颜色 [r,g,b] 0..1
     * @return 最接近的 W3C 颜色名称
     */
    public static String nearestName(double[] rgb) {
        double[] labIn = Lab.fromRgb(rgb);
        double minDist = Double.MAX_VALUE;
        String bestName = "";
        for (Map.Entry<String, double[]> entry : NAMED_COLORS.entrySet()) {
            double[] labNamed = Lab.fromRgb(entry.getValue());
            double d = Distance.deltaE2000(labIn, labNamed);
            if (d < minDist) {
                minDist = d;
                bestName = entry.getKey();
            }
        }
        return bestName;
    }
}