package cn.wisteria.common.util;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Engine;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;

import java.util.Map;
import java.util.function.Consumer;

public class JsScriptUtils {

    private static final Engine engine = Engine.newBuilder().option("engine.WarnInterpreterOnly", "false").build();

    private JsScriptUtils() {
    }

    public static String eval(String script, Map<String, Object> data, Consumer<Value> func) {
        try (Context context = Context.newBuilder("js").engine(engine)
            .allowHostAccess(HostAccess.ALL)
            .allowHostClassLookup(className -> true)
            .build()) {
            Value bindings = context.getBindings("js");
            if (null == func) {
                bindings.putMember("data", data);
            } else {
                func.accept(bindings);
            }
            Value eval = context.eval("js", script);
            return eval.asString();
        }
    }

    public static String eval(String script, Map<String, Object> data) {
        return eval(script, data, null);
    }

    public static String eval(String script, Consumer<Value> func) {
        return eval(script, null, func);
    }

}
