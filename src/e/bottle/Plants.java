package e.bottle;

public final class Plants {
    public static final int SUN = 0;
    public static final int SHADE = 1;

    public final String id, cn, latin, family, light, water, bloom, origin, note;

    private Plants(String id, String cn, String latin, String family, String light, String water, String bloom, String origin, String note) {
        this.id = id; this.cn = cn; this.latin = latin; this.family = family;
        this.light = light; this.water = water; this.bloom = bloom; this.origin = origin; this.note = note;
    }

    public static final Plants[] ALL = new Plants[] {
        new Plants("sunflower", "向日葵", "Helianthus annuus", "菊科", "喜阳", "中等，忌积水", "6—9 月", "北美洲",
            "花盘会随日光转动，成株可高达两米，是菊科里少见的直立大草本。"),
        new Plants("lavender", "薰衣草", "Lavandula angustifolia", "唇形科", "喜阳", "偏干，怕闷根", "6—8 月", "地中海沿岸",
            "窄叶含挥发油，揉碎后气味浓烈，喜欢干燥排水好的砾质土。"),
        new Plants("basil", "罗勒", "Ocimum basilicum", "唇形科", "喜阳", "充足但不积水", "7—9 月", "南亚",
            "对生叶，四棱茎，顶端抽穗时香气最盛，摘心可延长采收期。"),
        new Plants("rose", "月季", "Rosa chinensis", "蔷薇科", "喜阳", "中等，见干见湿", "4—10 月", "中国西南",
            "花原产中国，四季能开，被称为月月红。"),
        new Plants("echeveria", "石莲花", "Echeveria elegans", "景天科", "喜阳", "极少，宁干勿湿", "5—7 月", "墨西哥",
            "肉质叶排成莲座，光照充足时叶缘会泛红。"),
        new Plants("rosemary", "迷迭香", "Salvia rosmarinus", "唇形科", "喜阳", "偏干", "11 月—次年 4 月", "地中海沿岸",
            "木质细枝上密生针叶，耐旱怕涝，冬季也常绿。"),
        new Plants("monstera", "龟背竹", "Monstera deliciosa", "天南星科", "喜阴", "较高，喜湿", "6—8 月", "中南美洲",
            "叶面天然开裂成孔，成株会长出粗壮的攀援气生根。"),
        new Plants("fern", "铁线蕨", "Adiantum raddianum", "凤尾蕨科", "喜阴", "高，忌干燥", "不开花", "美洲热带",
            "不靠种子繁殖，靠孢子，叶柄细如黑铁丝，怕干燥也怕强光。"),
        new Plants("hosta", "玉簪", "Hosta plantaginea", "天门冬科", "喜阴", "中等偏湿", "7—9 月", "中国与日本",
            "花色洁白，傍晚开放，香气被称作白花之首。"),
        new Plants("aspidistra", "一叶兰", "Aspidistra elatior", "天门冬科", "喜阴", "少，极耐阴", "3—5 月", "中国南方",
            "少数能在几乎无光的室内存活的观叶植物，叶直接从根茎抽出。"),
        new Plants("pothos", "绿萝", "Epipremnum aureum", "天南星科", "喜阴", "中等，可水培", "极少开花", "所罗门群岛",
            "藤蔓带黄色斑纹，在室内几乎不开花，靠扦插繁殖。"),
        new Plants("asparagusfern", "文竹", "Asparagus setaceus", "天门冬科", "喜阴", "中等，喜湿润空气", "9—10 月", "非洲南部",
            "看似羽毛状叶片，其实那些绿色丝线是变形的茎，真正的叶退化成鳞片。"),
    };

    private Plants() { this("", "", "", "", "", "", "", "", ""); }

    public static Plants byId(String id) {
        for (Plants p : ALL) if (p.id.equals(id)) return p;
        return null;
    }

    public static int index(String id) {
        for (int i = 0; i < ALL.length; i++) if (ALL[i].id.equals(id)) return i;
        return -1;
    }

    public static String randomFor(boolean night, java.util.List<String> unlocked, boolean free) {
        java.util.List<String> fresh = new java.util.ArrayList<>();
        java.util.List<String> owned = new java.util.ArrayList<>();
        for (Plants p : ALL) {
            boolean sun = p.light.startsWith("喜阳");
            if (sun == night) continue;
            boolean have = unlocked != null && unlocked.contains(p.id);
            if (have) owned.add(p.id); else fresh.add(p.id);
        }
        if (free && !fresh.isEmpty() && !owned.isEmpty()) {
            java.util.List<String> pool = Math.random() < 0.72 ? owned : fresh;
            return pool.get((int) (Math.random() * pool.size()));
        }
        if (!fresh.isEmpty()) return fresh.get((int) (Math.random() * fresh.size()));
        if (!owned.isEmpty()) return owned.get((int) (Math.random() * owned.size()));
        java.util.List<String> all = new java.util.ArrayList<>();
        for (Plants p : ALL) all.add(p.id);
        return all.get((int) (Math.random() * all.size()));
    }

    public static boolean isSun(String id) {
        Plants p = byId(id);
        return p != null && p.light.startsWith("喜阳");
    }
}
