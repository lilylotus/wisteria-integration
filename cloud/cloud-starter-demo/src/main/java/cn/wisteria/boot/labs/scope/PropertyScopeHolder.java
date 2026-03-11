package cn.wisteria.boot.labs.scope;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class PropertyScopeHolder {

    private static final Map<String, String> propertyBeanJsonMap = new HashMap<>();

    static {
        propertyBeanJsonMap.put(PropertyBean.class.getName(), "{\"field1\":\"field1Value\",\"field2\":\"field2Value\"}");
        propertyBeanJsonMap.put(PropertyBean2.class.getName(), "{\"field1\":\"2field1Value\",\"field2\":\"2field2Value\"}");
    }

    public static String getPropertyBeanJson(String className) {
        return propertyBeanJsonMap.get(className);
    }

    public static void setPropertyBeanJson(String className, String json) {
        propertyBeanJsonMap.put(className, json);
    }

    @Getter
    @Setter
    public static class PropertyBean {

        private String field1;

        private String field2;

        @Override
        public String toString() {
            return "PropertyBean{" +
                "field1=(" + field1.hashCode() + ")'" + field1 + '\'' +
                ", field2=(" + field2.hashCode() + ")'" + field2 + '\'' +
                '}';
        }
    }

    @Getter
    @Setter
    public static class PropertyBean2 {

        private String field1;

        private String field2;

        @Override
        public String toString() {
            return "PropertyBean2{" +
                "field1=(" + field1.hashCode() + ")'" + field1 + '\'' +
                ", field2=(" + field2.hashCode() + ")'" + field2 + '\'' +
                '}';
        }
    }

}
