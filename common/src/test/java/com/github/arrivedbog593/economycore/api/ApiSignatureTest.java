package com.github.arrivedbog593.economycore.api;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Keeps the API from changing by accident.
 * <p>
 * From 1.0 on, the {@code api} package is a promise to other mods: in 1.x
 * things are only ever added to it. This writes down everything public in it
 * — every class, field, constructor and method, with its full signature — and
 * compares that with {@code src/test/resources/api-signature.txt}, which is
 * kept in git. Anything that differs fails here, before a release, rather
 * than in somebody else's mod after one.
 * <p>
 * An addition is fine, and so is the change once it is meant: run
 * {@code ./gradlew :common:test -PupdateApiSignature} to write the file
 * again, and the diff in git shows exactly what changed. A line that
 * disappeared or changed shape is a break, and waits for 2.0; until then
 * the old member stays, marked {@code @Deprecated}.
 */
class ApiSignatureTest {

    private static final Path SIGNATURE = Path.of("src/test/resources/api-signature.txt");
    private static final String PACKAGE = ApiSignatureTest.class.getPackageName();

    @Test
    void theApiIsWhatTheSignatureFileSays() throws IOException {
        // The package's own names without the package, so the file reads as Java does.
        String current = String.join("\n", describe()).replace(PACKAGE + ".", "") + "\n";
        if (Boolean.getBoolean("economycore.updateApiSignature")) {
            Files.writeString(SIGNATURE, current, StandardCharsets.UTF_8);
            return;
        }
        if (!Files.exists(SIGNATURE)) {
            fail("No " + SIGNATURE.toAbsolutePath()
                    + ". Write it with ./gradlew :common:test -PupdateApiSignature");
        }
        List<String> expected = Files.readAllLines(SIGNATURE, StandardCharsets.UTF_8);
        List<String> actual = current.lines().toList();
        List<String> gone = expected.stream().filter(line -> !actual.contains(line)).toList();
        List<String> added = actual.stream().filter(line -> !expected.contains(line)).toList();
        if (gone.isEmpty() && added.isEmpty()) {
            return;
        }
        StringBuilder message = new StringBuilder("The API changed.\n");
        if (!gone.isEmpty()) {
            message.append("\nRemoved or changed, which breaks the mods that use it:\n");
            gone.forEach(line -> message.append("  - ").append(line.strip()).append('\n'));
        }
        if (!added.isEmpty()) {
            message.append("\nAdded:\n");
            added.forEach(line -> message.append("  + ").append(line.strip()).append('\n'));
        }
        message.append("\nIf this is meant, write the file again: ./gradlew :common:test -PupdateApiSignature");
        fail(message.toString());
    }

    /** Every public class of the package and its public and protected members, sorted. */
    private static List<String> describe() {
        List<String> lines = new ArrayList<>();
        for (Class<?> type : publicClasses()) {
            lines.add(type.toGenericString());
            List<String> members = new ArrayList<>();
            for (Field field : type.getDeclaredFields()) {
                if (visible(field)) {
                    members.add(field.toGenericString());
                }
            }
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                if (visible(constructor)) {
                    members.add(constructor.toGenericString());
                }
            }
            for (Method method : type.getDeclaredMethods()) {
                if (visible(method) && !method.isBridge()) {
                    members.add(method.toGenericString());
                }
            }
            members.sort(Comparator.naturalOrder());
            members.forEach(member -> lines.add("    " + member));
        }
        return lines;
    }

    private static boolean visible(Member member) {
        int modifiers = member.getModifiers();
        return !member.isSynthetic() && (Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers));
    }

    /**
     * Read from the compiled classes, nested ones included; none of them is
     * initialised. Found through {@link Credits} rather than by the package's
     * name, which this test shares.
     */
    private static List<Class<?>> publicClasses() {
        URL root = Credits.class.getProtectionDomain().getCodeSource().getLocation();
        assertNotNull(root, "The api package's classes were not found");
        try (Stream<Path> files = Files.list(Path.of(root.toURI()).resolve(PACKAGE.replace('.', '/')))) {
            List<Class<?>> types = new ArrayList<>();
            for (Path file : files.toList()) {
                String name = file.getFileName().toString();
                if (!name.endsWith(".class") || name.equals("package-info.class")) {
                    continue;
                }
                Class<?> type = Class.forName(PACKAGE + "." + name.substring(0, name.length() - ".class".length()),
                        false, ApiSignatureTest.class.getClassLoader());
                if (isPublic(type) && !type.isAnonymousClass() && !type.isSynthetic()) {
                    types.add(type);
                }
            }
            types.sort(Comparator.comparing(Class::getName));
            return types;
        } catch (IOException | URISyntaxException | ClassNotFoundException e) {
            throw new AssertionError("Could not read the api package", e);
        }
    }

    /** Public itself, and every class it is nested in. */
    private static boolean isPublic(Class<?> type) {
        for (Class<?> at = type; at != null; at = at.getDeclaringClass()) {
            if (!Modifier.isPublic(at.getModifiers())) {
                return false;
            }
        }
        return true;
    }
}
