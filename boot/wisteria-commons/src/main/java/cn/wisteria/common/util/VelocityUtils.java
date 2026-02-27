package cn.wisteria.common.util;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;
import org.apache.velocity.runtime.resource.loader.FileResourceLoader;

import java.io.StringWriter;
import java.util.Map;
import java.util.Properties;

/**
 * velocity 模版工具
 */
public class VelocityUtils {

    public static String classPathTemplate(String classPathTemplate, Map<String, Object> params) {
        Properties p = new Properties();
        // 加载 classpath 目录下的 vm 文件
        p.setProperty("resource.loader.class.class", ClasspathResourceLoader.class.getName());
        p.setProperty(RuntimeConstants.RESOURCE_LOADERS, "class");
        // 定义字符集
        p.setProperty(RuntimeConstants.INPUT_ENCODING, RuntimeConstants.ENCODING_DEFAULT);
        // 初始化模版引擎
        VelocityEngine ve = new VelocityEngine();
        ve.init(p);
        Template template = ve.getTemplate(classPathTemplate);
        return velocityTemplateParse(template, params);
    }

    public static String filePathTemplate(String filePathTemplate, Map<String, Object> params) {
        Properties p = new Properties();
        // 加载目录下的 vm 文件
        p.setProperty("resource.loader.file.class", FileResourceLoader.class.getName());
        p.setProperty(RuntimeConstants.RESOURCE_LOADERS, "file");
        // 定义字符集
        p.setProperty(RuntimeConstants.INPUT_ENCODING, RuntimeConstants.ENCODING_DEFAULT);
        // 初始化模版引擎
        VelocityEngine ve = new VelocityEngine();
        ve.init(p);
        Template template = ve.getTemplate(filePathTemplate);
        return velocityTemplateParse(template, params);
    }

    public static String fileOrClassPathTemplate(String pathTemplate, Map<String, Object> params) {
        Properties p = new Properties();
        p.setProperty(RuntimeConstants.RESOURCE_LOADERS, "file,class");
        // 文件目录 vm 加载配置
        p.setProperty("resource.loader.file.description", "Velocity File Resource Loader");
        p.setProperty("resource.loader.file.class", FileResourceLoader.class.getName());
        p.setProperty("resource.loader.file.cache", "false");
        // p.setProperty("resource.loader.file.path", ".");
        p.setProperty("resource.loader.file.path", "");
        p.setProperty("resource.loader.file.modification_check_interval", "2");
        // ClassPath vm 加载配置
        p.setProperty("resource.loader.class.description", "Velocity Classpath Resource Loader");
        p.setProperty("resource.loader.class.class", ClasspathResourceLoader.class.getName());
        p.setProperty("resource.loader.class.cache", "false");
        p.setProperty("resource.loader.class.modification_check_interval", "2");
        // 定义字符集
        p.setProperty(RuntimeConstants.INPUT_ENCODING, RuntimeConstants.ENCODING_DEFAULT);
        // 初始化模版引擎
        VelocityEngine ve = new VelocityEngine();
        ve.init(p);
        Template template = ve.getTemplate(pathTemplate);
        return velocityTemplateParse(template, params);
    }

    public static String textTemplate(String templateContent, Map<String, Object> params) {
        Properties p = new Properties();
        // 定义字符集
        p.setProperty(RuntimeConstants.INPUT_ENCODING, RuntimeConstants.ENCODING_DEFAULT);
        // 初始化模版引擎
        VelocityEngine ve = new VelocityEngine();
        ve.init(p);
        VelocityContext vc = new VelocityContext();
        params.forEach(vc::put);
        StringWriter sw = new StringWriter(128);
        ve.evaluate(vc, sw, "TextTemplate", templateContent);
        sw.flush();
        return sw.toString();
    }

    public static String velocityTemplateParse(Template template, Map<String, Object> params) {
        VelocityContext vc = new VelocityContext();
        params.forEach(vc::put);
        StringWriter sw = new StringWriter(128);
        template.merge(vc, sw);
        sw.flush();
        return sw.toString();
    }

}
