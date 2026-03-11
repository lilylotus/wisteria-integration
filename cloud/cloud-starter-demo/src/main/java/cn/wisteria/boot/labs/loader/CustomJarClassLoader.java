package cn.wisteria.boot.labs.loader;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class CustomJarClassLoader extends URLClassLoader {

    private static final Logger log = LoggerFactory.getLogger(CustomJarClassLoader.class);

    private final URL[] urls;

    public CustomJarClassLoader(URL[] urls, ClassLoader parent) {
        super(urls, parent);
        this.urls = urls;
    }

    public void addJar(String jarPath) throws MalformedURLException {
        addURL(new File(jarPath).toURI().toURL());
    }

    public void fileSpringClass() {
        Map<String, List<String>> jarMap = parseClassName();
        Map<String, List<Class<?>>> clazzMap = new HashMap<>(4);

        for (Map.Entry<String, List<String>> et : jarMap.entrySet()) {
            String key = et.getKey();
            List<String> classNameList = et.getValue();
            List<Class<?>> clazzList = new ArrayList<>(10);
            clazzMap.put(key, clazzList);
            try {
                for (String clazzName : classNameList) {
                    Class<?> clazz = loadClass(clazzName);
                    Annotation[] declaredAnnotations = clazz.getDeclaredAnnotations();
                    if (0 == declaredAnnotations.length) {
                        continue;
                    }
                    if (clazz.isAnnotationPresent(Component.class) ||
                        clazz.isAnnotationPresent(Service.class) ||
                        clazz.isAnnotationPresent(Repository.class) ||
                        clazz.isAnnotationPresent(RestController.class) ||
                        clazz.isAnnotationPresent(Controller.class)) {
                        clazzList.add(clazz);
                    }
                }
            } catch (ClassNotFoundException e) {
                log.error("解析类异常 [{}]", key, e);
            }
        }
    }

    public Map<String, List<String>> parseClassName() {
        if (null == urls) {
            return Collections.emptyMap();
        }
        Map<String, List<String>> jarClassMap = new HashMap<>(4);
        for (URL url : urls) {
            List<String> classNames = parseJar(url);
            if (!classNames.isEmpty()) {
                jarClassMap.put(url.getFile(), classNames);
            }
        }
        return jarClassMap;
    }

    public List<String> parseJar(URL url) {
        List<String> classNames = new ArrayList<>(10);
        try (JarFile jar = new JarFile(url.getFile())) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();
                if (entryName.endsWith(".class")) {
                    String className = entryName.replace("/", ".").substring(0, entryName.length() - 6);
                    classNames.add(className);
                }
            }
        } catch (IOException e) {
            log.error("解析 jar 包 [{}] 异常", url, e);
        }
        return classNames;
    }


    public static void main(String[] args) throws MalformedURLException {
        String jarStr = "D:\\space\\coding\\java-demo\\build\\libs\\java-demo-1.0-SNAPSHOT.jar";
        File jarFile = new File(jarStr);
        URL url = jarFile.toURI().toURL();

        CustomJarClassLoader loader = new CustomJarClassLoader(new URL[]{url}, CustomJarClassLoader.class.getClassLoader());

        try (JarFile jar = new JarFile(url.getFile())) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();
                if (entryName.endsWith(".class")) {
                    String className = entryName.replace("/", ".").substring(0, entryName.length() - 6);
                    System.out.println(entryName + " -> " + className);

                    Class<?> clazz = loader.loadClass(className);
                    System.out.println(clazz);
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            log.error("解析 jar 包 [{}] 异常", url, e);
        }
    }

    public static void main2(String[] args) throws Exception {
        // 使用示例
        URL url = new File("D:\\space\\coding\\java-demo\\build\\libs\\java-demo-1.0-SNAPSHOT.jar").toURI().toURL();
        CustomJarClassLoader loader = new CustomJarClassLoader(new URL[]{url}, CustomJarClassLoader.class.getClassLoader());
        //loader.addJar("/path/to/plugin.jar");
//        Class<?> clazz = loader.loadClass("com.plugin.MyBean");

        Enumeration<URL> resources = loader.getResources("META-INF/plugins.factories");
        while (resources.hasMoreElements()) {
            URL el = resources.nextElement();
            URLConnection urlConnection = el.openConnection();
            InputStream inputStream = urlConnection.getInputStream();
            IOUtils.readLines(inputStream, StandardCharsets.UTF_8).forEach(System.out::println);
        }

    }

}
