package cn.wisteria.boot.labs.loader;

import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Enumeration;

public class CustomClassLoader extends ClassLoader {

    /**
     * 自定义类加载路径
     */
    private final String classPath;

    public CustomClassLoader(String classPath, ClassLoader parent) {
        super(parent);
        this.classPath = classPath;
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        try {
            // 从指定路径加载类字节码
            byte[] bytes = loadClassBytes(name);
            if (0 == bytes.length) {
                return super.findClass(name);
            }
            return defineClass(name, bytes, 0, bytes.length);
        } catch (IOException e) {
            throw new ClassNotFoundException(name);
        }
    }

    private byte[] loadClassBytes(String className) throws IOException {
        String path = className.replace('.', File.separatorChar) + ".class";
        Path fullPath = Paths.get(classPath, path);
        if (fullPath.toFile().exists()) {
            return Files.readAllBytes(fullPath);
        } else {
            return new byte[0];
        }
    }

    @Override
    public InputStream getResourceAsStream(String name) {
        try {
            Path resourcePath = Paths.get(classPath, name);
            return Files.newInputStream(resourcePath);
        } catch (IOException e) {
            return super.getResourceAsStream(name);
        }
    }

    @Override
    public Enumeration<URL> getResources(String name) throws IOException {
        Path pt = Paths.get(classPath, name);
        if (pt.toFile().exists()) {
            URL url = pt.toUri().toURL();
            return Collections.enumeration(Collections.singleton(url));
        }
        return getParent().getResources(name);
    }

    public static void main(String[] args) throws IOException {
        CustomClassLoader loader = new CustomClassLoader("D:\\coding\\loader\\build", CustomClassLoader.class.getClassLoader());
        Enumeration<URL> resources = loader.getResources("resources/main/loader-test.yaml");
        while (resources.hasMoreElements()) {
            URL resource = resources.nextElement();
            URLConnection urlConnection = resource.openConnection();
            InputStream inputStream = urlConnection.getInputStream();
            IOUtils.readLines(inputStream, StandardCharsets.UTF_8).forEach(System.out::println);
        }
    }
}
