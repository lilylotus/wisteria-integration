package cn.wisteria.common.util;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Engine;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;
import org.junit.jupiter.api.Test;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import java.util.HashMap;
import java.util.Map;

class ScriptEngineManagerTest {

    @Test
    void test() throws ScriptException {
        ScriptEngineManager manager = new ScriptEngineManager();
//        ScriptEngine engine = manager.getEngineByName("JavaScript");
        ScriptEngine engine = manager.getEngineByName("nashorn");
        Map<String, Object> data = new HashMap<>(8);
        data.put("id", 123456L);
        data.put("a", 2);
        data.put("b", 3);
        data.put("name", "ScriptEngineManagerName");

        String script = "data.b * data.a";
        String addScript = "function add(a, b) {\n" +
            "    return a + b;\n" +
            "}\n" +
            "add(data.a, data.b) + data.b;";

        engine.put("data", data);
        Object result = engine.eval(addScript);
        System.out.println("result [" + result + "]");
    }

    @Test
    void testJs() {
        Map<String, Object> data = new HashMap<>(8);
        data.put("id", 123456L);
        data.put("a", 2);
        data.put("b", 3);
        data.put("name", "ScriptEngineManagerName");
        String addScript = "function add(a, b) {\n" +
            "    return a + b;\n" +
            "}\n" +
            "data.a;";
        // 创建 JavaScript 上下文
        try (Context context = Context.create("js")) {
            // 执行简单 JavaScript 代码
            Value result = context.eval("js",
                "let x = 10;\n" +
                    "let y = 20;\n" +
                    "x + y;");
            System.out.println("计算结果: " + result.asInt()); // 输出: 计算结果: 30
            context.getBindings("js").putHashEntry("data", "xx");
            Value js = context.eval("js", addScript);
            System.out.println(js);
        }
    }

    @Test
    void testJavaScriptJs() {
        String json = "{\"authnSessionId\":\"f8acfa370cc44c9da1760a62c7e220df\",\"principal\":{\"id\":\"sysadmin\",\"userId\":\"297403360676491264\",\"attributes\":{\"id\":\"297403360676491264\",\"userName\":\"sysadmin\",\"displayName\":\"系统管理员\",\"displayPy\":\"xitongguanliyuan\",\"sex\":0,\"mobile\":\"19900000001\",\"status\":2000,\"tenantId\":\"1\",\"origin\":0,\"country\":\"1001\",\"activateTime\":\"1764230409000\",\"type\":\"2\",\"secretLevel\":\"4\",\"createBy\":\"286817514570375168\",\"createTime\":\"1764230409000\",\"updateBy\":\"297403360676491264\",\"updateTime\":\"1767942815000\",\"workNo\":\"0000001\",\"birthday\":\"1520352000000\",\"idCardNo\":\"110101201803071637\",\"swEmail\":\"caolei@koal.com\",\"politicsStatus\":\"y\",\"nativePlace\":\"xxxxxx\",\"workTime\":\"xxxxxx\",\"lastLoginTime\":\"2026-01-09 15:11:35\",\"userType\":0,\"majorCompanyId\":\"46744203784306688\",\"majorDeptId\":\"46744203784306688\",\"userJobList\":[{\"userId\":\"297403360676491264\",\"userJobType\":0,\"companyJobInfo\":{\"id\":\"297403360898789376\",\"userId\":\"297403360676491264\",\"email\":\"caolei@koal.com\",\"userOfficePhone\":\"\",\"officeAddress\":\"\",\"orgId\":\"46744203784306688\",\"jobType\":0,\"orgName\":\"全部机构\",\"fullPath\":\"46744203784306688/\",\"fullName\":\"全部机构>\",\"parentId\":\"0\"},\"userJobList\":[{\"id\":\"297403360898789377\",\"userId\":\"297403360676491264\",\"orgId\":\"46744203784306688\",\"jobType\":1,\"status\":2000,\"orgName\":\"全部机构\",\"fullPath\":\"46744203784306688/\",\"fullName\":\"全部机构>\",\"orgNo\":\"42254124\",\"parentId\":\"0\"}],\"authzAppIds\":[\"0\"]}],\"firstLogin\":0,\"pwdUpdateTime\":1764231072000,\"extendAttribute\":{\"roleIds\":[\"1\"]},\"successfulAuthenticationHandlers\":[\"pwd\"],\"authenticationMethod\":\"pwd\",\"deviceInfo\":{\"deviceName\":\"CHROME\",\"deviceModel\":\"WEB\",\"deviceOs\":\"Windows 10\",\"deviceOsVersion\":\"Windows 10\",\"deviceMac\":\"unknown\",\"deviceIp\":\"10.4.100.199\",\"appVersion\":\"CHROME_144.0.0.0\",\"userAgent\":\"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/144.0.0.0 Safari/537.36 Edg/144.0.0.0\",\"abnormalLogin\":false,\"browserFingerprint\":\"53503d41-e6c0-4081-a188-0be7d916eca4\"},\"session\":{\"sessionId\":\"f8acfa370cc44c9da1760a62c7e220df\",\"expireIn\":7200},\"ct\":\"jcaUwYcjDa8iRPzCTrfCGk1AygzaRl/E/JOvRcNSuDO3m2QTZWHxrfEZJBL09png\",\"loginSuccessTime\":\"2026-02-08 16:00:31\"}},\"authnResult\":{\"authnScore\":0,\"successes\":{\"pwd\":{\"id\":\"sysadmin\",\"authnTypeInstanceId\":\"pwd\",\"type\":\"pwd\",\"attrs\":{\"authnTypeInstanceId\":\"pwd\",\"username\":\"sysadmin\"}}}},\"createTime\":1770537631863,\"updateTime\":1770537631863,\"tickets\":[{\"ticketId\":\"ST-097611efe6f541f2a1e79a4beff1eff9\",\"serviceId\":\"0\",\"protocol\":\"CAS\",\"createTime\":1770537631991}],\"deviceInfo\":{\"deviceName\":\"CHROME\",\"deviceModel\":\"WEB\",\"deviceOs\":\"Windows 10\",\"deviceOsVersion\":\"Windows 10\",\"deviceMac\":\"unknown\",\"deviceIp\":\"10.4.100.199\",\"appVersion\":\"CHROME_144.0.0.0\",\"userAgent\":\"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/144.0.0.0 Safari/537.36 Edg/144.0.0.0\",\"abnormalLogin\":false,\"browserFingerprint\":\"53503d41-e6c0-4081-a188-0be7d916eca4\"},\"accessType\":\"browser\",\"isVerifiedPwd\":false,\"isNewLogin\":false,\"relatedTgt\":false}";
        Map<String, Object> dataMap = JacksonUtils.toObj(json, JacksonUtils.MAP_OBJECT_REFERENCE);
        Map<String, Object> principal = (Map<String, Object>) dataMap.get("principal");
        Map<String, Object> attributes = (Map<String, Object>) principal.get("attributes");
        Map<String, Object> data = new HashMap<>(8);
        data.put("id", 123456L);
        data.put("a", 2);
        data.put("b", 3);
        data.put("name", "ScriptEngineManagerName");
        String addScript = "function add(a, b) {\n" +
            "    return a + b;\n" +
            "}\n" +
            "function safeGetElementES6(arr, index = 0) {\n" +
            "    // 使用可选链操作符 ?.\n" +
            "    //const value = arr?.[index];\n" +
            "    // 使用空值合并运算符 ??\n" +
            "    //return value ?? null;\n" +
            "    return arr?.[index] ?? null;\n" +
            "}\n" +
            "function objIsNull(obj) {\n" +
            "    return (null === obj || undefined === obj);\n" +
            "}\n" +
            "function convert(data) {\n" +
            "    if (objIsNull(data) || objIsNull(data.userJobList)) return null;\n" +
            "    let obj = safeGetElementES6(data.userJobList, 0);\n" +
//            "    console.log('obj', obj)\n" +
            "    if (objIsNull(obj) || objIsNull(obj.userJobList)) return null;\n" +
            "    obj = safeGetElementES6(obj.userJobList, 0);\n" +
//            "    console.log('obj', obj)\n" +
            "    if (objIsNull(obj)) return null;\n" +
            "    return obj?.orgName;\n" +
            "    //return data.userJobList[0].userJobList[0].orgName;\n" +
            "}\n" +
            "function convert2(data) {\n" +
            "    if (objIsNull(data) || objIsNull(data.userJobList)) return null;\n" +
            "    let obj = (data.userJobList?.[0] ?? null);\n" +
//            "    console.log('obj', obj)\n" +
            "    if (objIsNull(obj) || objIsNull(obj.userJobList)) return null;\n" +
            "    obj = (obj.userJobList?.[0] ?? null);\n" +
//            "    console.log('obj', obj)\n" +
            "    if (objIsNull(obj)) return null;\n" +
            "    return obj?.orgName;\n" +
            "}\n" +
            "convert2(attributes) + ':' + convert(attributes);";
        try (Engine engine = Engine.newBuilder().option("engine.WarnInterpreterOnly", "false").build();
             Context context = Context.newBuilder("js")
                 .engine(engine)
                 .allowHostAccess(HostAccess.ALL)
                 .allowHostClassLookup(className -> true)
                 .build()) {
            context.getBindings("js").putMember("data", data);
            context.getBindings("js").putMember("attributes", attributes);
            Value eval = context.eval("js", addScript);
            System.out.println("result [" + eval + "]");
            System.out.println("result string [" + eval.asString() + "]");
        }

        String result = JsScriptUtils.eval(addScript, e -> {
            e.putMember("data", data);
            e.putMember("attributes", attributes);
        });
        System.out.println("result [" + result + "]");
    }

}
