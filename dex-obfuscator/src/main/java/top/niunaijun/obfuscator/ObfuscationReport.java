package top.niunaijun.obfuscator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ObfuscationReport {
    public static final ObfuscationReport NO_OP = new ObfuscationReport(true);

    private final boolean noOp;
    private final long startedAtMs = System.currentTimeMillis();
    private long finishedAtMs;
    private int visitedMethods;
    private int acceptedMethods;
    private int skippedMethods;
    private int failedMethods;
    private final List<String> skippedReasons = new ArrayList<>();
    private final List<String> failures = new ArrayList<>();

    public ObfuscationReport() {
        this(false);
    }

    private ObfuscationReport(boolean noOp) {
        this.noOp = noOp;
    }

    public synchronized void onVisited(String className, String methodName, int stmtCount) {
        if (noOp) {
            return;
        }
        visitedMethods++;
    }

    public synchronized void onAccepted(String className, String methodName) {
        if (noOp) {
            return;
        }
        acceptedMethods++;
    }

    public synchronized void onSkipped(String className, String methodName, String reason) {
        if (noOp) {
            return;
        }
        skippedMethods++;
        skippedReasons.add(className + "#" + methodName + " :: " + reason);
    }

    public synchronized void onFailure(ObfuscationException exception) {
        if (noOp) {
            return;
        }
        failedMethods++;
        failures.add(exception.getMessage());
    }

    public synchronized void markFinished() {
        if (noOp) {
            return;
        }
        finishedAtMs = System.currentTimeMillis();
    }

    public synchronized List<String> getFailures() {
        return Collections.unmodifiableList(new ArrayList<>(failures));
    }

    public synchronized void mergeFrom(ObfuscationReport other) {
        if (noOp || other == null || other.noOp) {
            return;
        }
        this.visitedMethods += other.visitedMethods;
        this.acceptedMethods += other.acceptedMethods;
        this.skippedMethods += other.skippedMethods;
        this.failedMethods += other.failedMethods;
        this.skippedReasons.addAll(other.skippedReasons);
        this.failures.addAll(other.failures);
    }

    public synchronized String toJson() {
        if (noOp) {
            return "{}";
        }
        long end = finishedAtMs == 0 ? System.currentTimeMillis() : finishedAtMs;
        StringBuilder builder = new StringBuilder(1024);
        builder.append("{\n");
        builder.append("  \"startedAtMs\": ").append(startedAtMs).append(",\n");
        builder.append("  \"finishedAtMs\": ").append(end).append(",\n");
        builder.append("  \"durationMs\": ").append(end - startedAtMs).append(",\n");
        builder.append("  \"visitedMethods\": ").append(visitedMethods).append(",\n");
        builder.append("  \"acceptedMethods\": ").append(acceptedMethods).append(",\n");
        builder.append("  \"skippedMethods\": ").append(skippedMethods).append(",\n");
        builder.append("  \"failedMethods\": ").append(failedMethods).append(",\n");
        appendJsonArray(builder, "skippedReasons", skippedReasons);
        builder.append(",\n");
        appendJsonArray(builder, "failures", failures);
        builder.append("\n}");
        return builder.toString();
    }

    public synchronized void writeTo(File file) throws IOException {
        if (noOp || file == null) {
            return;
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            outputStream.write(toJson().getBytes(StandardCharsets.UTF_8));
        }
    }

    private void appendJsonArray(StringBuilder builder, String name, List<String> values) {
        builder.append("  \"").append(name).append("\": [");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append("\"").append(escape(values.get(i))).append("\"");
        }
        builder.append("]");
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
