package com.ums.orchestration.config.observability;

import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.Span;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

// Only time Spring-managed invocations. Never read or serialize arguments, return values or SQL.
@Aspect
@Order(Ordered.HIGHEST_PRECEDENCE + 50)
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "ums.telemetry.enabled", havingValue = "true")
public class OperationTracing {
    private final ObjectProvider<Tracer> tracers;
    public OperationTracing(ObjectProvider<Tracer> tracers) { this.tracers = tracers; }

    @Around("execution(* javax.sql.DataSource+.getConnection(..))")
    public Object connection(ProceedingJoinPoint p) throws Throwable { return timed("db.connection.acquire", p); }

    @Around("execution(* org.springframework.jdbc.core.JdbcOperations+.batchUpdate(..))")
    public Object batch(ProceedingJoinPoint p) throws Throwable { return timed("db.batch.update", p); }

    @Around("execution(* org.springframework.jdbc.core.JdbcOperations+.query*(..)) || " +
            "execution(* org.springframework.jdbc.core.JdbcOperations+.update(..))")
    public Object sql(ProceedingJoinPoint p) throws Throwable { return timed("db.query", p); }

    @Around("execution(* org.springframework.data.repository.Repository+.*(..)) && !execution(* java.lang.Object.*(..))")
    public Object repository(ProceedingJoinPoint p) throws Throwable { return timed("jpa.repository", p); }

    // This domain adapter does not implement Spring Data Repository, so the generic repository pointcut cannot see it.
    @Around("execution(* com.ums.orchestration.application.requests.SendRequestRequestService.request(..))")
    public Object sendRequest(ProceedingJoinPoint p) throws Throwable { return timed("send.request.lookup", p); }

    @Around("execution(* com.ums.orchestration.adaptor.out.persistance.jpa.adapter.SendRequestJpaRepositoryAdapter.findWithScheduleById(..))")
    public Object sendRequestRepository(ProceedingJoinPoint p) throws Throwable { return timed("jpa.repository", p); }

    @Around("execution(* *..AwsS3Repository.getFileContent(..)) || execution(* *..AwsS3Repository.download(..))")
    public Object storage(ProceedingJoinPoint p) throws Throwable {
        return timed(p.getSignature().getName().equals("download") ? "s3.download" : "s3.get", p);
    }

    @Around("execution(* *..SendRequestUploadFileReader.read(..))")
    public Object excel(ProceedingJoinPoint p) throws Throwable { return timed("excel.parse", p); }

    @Around("execution(* *..SendRequestService.create(..))")
    public Object create(ProceedingJoinPoint p) throws Throwable { return timed("send.request.create", p); }

    @Around("execution(* *..SendRequestUploadEventListener.listen(..))")
    public Object upload(ProceedingJoinPoint p) throws Throwable { return timed("upload.process", p); }

    @Around("execution(* *..SendManager.send(..))")
    public Object email(ProceedingJoinPoint p) throws Throwable { return timed("email.process", p); }

    private Object timed(String operation, ProceedingJoinPoint p) throws Throwable {
        Tracer tracer = tracers.getIfAvailable();
        Span current = tracer == null ? null : tracer.currentSpan();
        if (current == null || !Boolean.TRUE.equals(current.context().sampled())) return p.proceed();
//        Span child = tracer.nextSpan().name(operation).start();
        MethodSignature signature = (MethodSignature) p.getSignature();
        String className = signature.getDeclaringTypeName();
        if (operation.equals("jpa.repository")) {
            Class<?> targetClass = AopUtils.getTargetClass(p.getTarget());
            Class<?> repository = java.util.Arrays.stream(targetClass.getInterfaces())
                    .filter(type -> org.springframework.data.repository.Repository.class.isAssignableFrom(type))
                    .filter(type -> !type.getName().startsWith("org.springframework.data."))
                    .filter(type -> !type.getName().startsWith("org.springframework.data.repository."))
                    .findFirst().orElse(signature.getDeclaringType());
            className = repository.getName();
        }

        String methodName = signature.getName();
        String safeRequestId = requestId(signature, p.getArgs());

        Span child = tracer.nextSpan()
                .name(className + "." + methodName)
                .tag("ums.operation", operation)
                .tag("code.namespace", className)
                .tag("code.function", methodName)
                .tag("ums.send.request.id", safeRequestId)
                .start();
        try (Tracer.SpanInScope ignored = tracer.withSpan(child)) {
            return p.proceed();
        } catch (Throwable error) {
            child.error(new IllegalStateException("operation failed"));
            throw error;
        } finally {
            child.end();
        }
    }

    private String requestId(MethodSignature signature, Object[] arguments) {
        if (signature.getDeclaringTypeName().equals("com.ums.orchestration.application.requests.SendRequestRequestService")
                && signature.getName().equals("request")
                && arguments.length > 0
                && arguments[0] instanceof Number id) {
            String value = id.toString();
            if (value.matches("[0-9]{1,20}")) return value;
        }
        var parameters = signature.getMethod().getParameters();
        for (int i = 0; i < Math.min(parameters.length, arguments.length); i++) {
            String name = parameters[i].getName();
            if ((name.equalsIgnoreCase("sendRequestId") || name.equalsIgnoreCase("requestId"))
                    && arguments[i] instanceof CharSequence value
                    && value.toString().matches("[A-Za-z0-9_-]{1,64}")) {
                return value.toString();
            }
        }
        return "";
    }
}
