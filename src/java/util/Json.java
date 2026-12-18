package util;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Penulis JSON sederhana tanpa library tambahan.
 * Mendukung Map, Collection, String, Number, Boolean, null, dan objek lain (pakai toString()).
 */
public final class Json {

    private Json() {
    }

    /** Membuat Map berurutan dari pasangan kunci-nilai: Json.obj("ok", true, "pesan", "Berhasil"). */
    public static Map<String, Object> obj(Object... kunciNilai) {
        if (kunciNilai.length % 2 != 0) {
            throw new IllegalArgumentException("Jumlah argumen harus genap (kunci, nilai)");
        }
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < kunciNilai.length; i += 2) {
            map.put(String.valueOf(kunciNilai[i]), kunciNilai[i + 1]);
        }
        return map;
    }

    public static String tulis(Object nilai) {
        StringBuilder sb = new StringBuilder();
        tulis(sb, nilai);
        return sb.toString();
    }

    private static void tulis(StringBuilder sb, Object nilai) {
        if (nilai == null) {
            sb.append("null");
        } else if (nilai instanceof Number || nilai instanceof Boolean) {
            sb.append(nilai);
        } else if (nilai instanceof Map) {
            sb.append('{');
            boolean pertama = true;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) nilai).entrySet()) {
                if (!pertama) {
                    sb.append(',');
                }
                teks(sb, String.valueOf(e.getKey()));
                sb.append(':');
                tulis(sb, e.getValue());
                pertama = false;
            }
            sb.append('}');
        } else if (nilai instanceof Collection) {
            sb.append('[');
            boolean pertama = true;
            for (Object o : (Collection<?>) nilai) {
                if (!pertama) {
                    sb.append(',');
                }
                tulis(sb, o);
                pertama = false;
            }
            sb.append(']');
        } else {
            teks(sb, nilai.toString());
        }
    }

    private static void teks(StringBuilder sb, String s) {
        sb.append('"');
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                case '<': sb.append("\\u003c"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }
}
