package top.niunaijun.obfuscator;

public class ObfuscationException extends RuntimeException {
    private final String className;
    private final String methodName;
    private final String stage;

    public ObfuscationException(String className, String methodName, String stage, Throwable cause) {
        super(buildMessage(className, methodName, stage), cause);
        this.className = className;
        this.methodName = methodName;
        this.stage = stage;
    }

    private static String buildMessage(String className, String methodName, String stage) {
        return "Obfuscation failed at stage=" + stage + ", class=" + className + ", method=" + methodName;
    }

    public String getClassNameValue() {
        return className;
    }

    public String getMethodNameValue() {
        return methodName;
    }

    public String getStage() {
        return stage;
    }
}
