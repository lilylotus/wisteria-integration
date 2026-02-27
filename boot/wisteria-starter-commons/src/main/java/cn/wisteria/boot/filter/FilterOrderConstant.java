package cn.wisteria.boot.filter;

import org.springframework.core.Ordered;

/**
 * 过滤器顺序常量定义，排序按文件命名字母顺序排序
 *
 * @author luck
 */
public enum FilterOrderConstant {

    SERVLET_REQUEST(HttpServletRequestFilter.class, Ordered.HIGHEST_PRECEDENCE),
    REPEATEDLY_REQUEST(RepeatedlyRequestWrapperFilter.class, Ordered.HIGHEST_PRECEDENCE + 100);

    private final Class<?> filter;

    private final int order;

    FilterOrderConstant(Class<?> filter, int order) {
        this.filter = filter;
        this.order = order;
    }

    public Class<?> getFilter() {
        return filter;
    }

    public int getOrder() {
        return order;
    }

}
