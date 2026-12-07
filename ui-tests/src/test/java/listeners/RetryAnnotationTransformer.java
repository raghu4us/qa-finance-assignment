package listeners;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Attaches RetryAnalyzer globally to all @Test methods in the suite.
 */
public class RetryAnnotationTransformer implements IAnnotationTransformer {

    @Override
    public void transform(ITestAnnotation annotation, Class testClass,
                          Constructor testConstructor, Method testMethod) {
        Class<?> current = annotation.getRetryAnalyzerClass();
        if (current == null || "DisabledRetryAnalyzer".equals(current.getSimpleName())) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }
}
