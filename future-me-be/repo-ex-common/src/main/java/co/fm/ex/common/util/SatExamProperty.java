package co.fm.ex.common.util;

import java.util.HashMap;
import java.util.Map;

public interface SatExamProperty {
    interface ReadAndWriting{
        int NUMBER_QUESTION = 27;
        Map<String,Integer> DOMAIN_PERCENT = new HashMap<>() {{
            put("craft and structure", 28);
            put("information and ideas", 26);
            put("standard english conventions", 26);
            put("expression of ideas", 20);
        }};
    }
    interface Math{
        int NUMBER_QUESTION = 22;
        Map<String,Integer> DOMAIN_PERCENT = new HashMap<>() {{
            put("algebra", 35);
            put("advanced math", 35);
            put("problem solving and data analysis", 15);
            put("geometry and trigonometry", 15);
        }};
    }
}
