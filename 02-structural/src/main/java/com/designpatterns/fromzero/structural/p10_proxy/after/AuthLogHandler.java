package com.designpatterns.fromzero.structural.p10_proxy.after;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Objects;

/**
 * 【角色自我介绍 · 动态代理“通用门卫守则”】
 * 静态代理要给每栋楼手写一个保安类，太费劲了；
 * 有了我这份通用守则，Java 就能在运行时自动变出对应大门的机器人保安——不管是订单楼还是用户楼，一份守则全包圆！
 */
public class AuthLogHandler implements InvocationHandler {
    private final Object real;
    private final AuthContext authContext;
    private final AuditLogger auditLogger;

    public AuthLogHandler(Object real, AuthContext authContext, AuditLogger auditLogger) {
        this.real = Objects.requireNonNull(real, "real must not be null");
        this.authContext = Objects.requireNonNull(authContext, "authContext must not be null");
        this.auditLogger = Objects.requireNonNull(auditLogger, "auditLogger must not be null");
    }

    // 【辅助代码，先不用细看】Java 动态代理固定模板：传入真业主和它的接口，现场自动造出一个长相一模一样的保安替身
    @SuppressWarnings("unchecked")
    public static <T> T createProxy(T real, Class<T> interfaceType, AuthContext authContext, AuditLogger auditLogger) {
        Objects.requireNonNull(interfaceType, "interfaceType must not be null");
        if (!interfaceType.isInterface()) {
            throw new IllegalArgumentException("JDK 动态代理要求目标类型必须是接口: " + interfaceType.getName());
        }
        return (T) Proxy.newProxyInstance(
                interfaceType.getClassLoader(),
                new Class<?>[]{interfaceType},
                new AuthLogHandler(real, authContext, auditLogger)
        );
    }

    /**
     * 【保安总闸门】访客在机器人保安身上调的任何方法，都会先拐进这里把关！
     * 查完权限、记完账后，再把活转交给真正的屋里业主 real（绝不能回调 proxy 自己，否则会无限转圈）。
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 【辅助代码，先不用细看】toString、equals 等对象自带方法直接放行，避免调试或打印时误触发查权限
        if (method.getDeclaringClass() == Object.class) {
            return invokeTarget(method, args);
        }

        // 拼好“哪栋楼.干啥事”和参数，准备写进访客登记本
        String methodLabel = method.getDeclaringClass().getSimpleName() + "." + method.getName();
        String argSummary = args == null ? "[]" : Arrays.toString(args);

        // 只读查询直接放行；会改动数据的敏感操作，必须先查管理员通行证 + 记账！
        if (!isReadOnlyQuery(method.getName())) {
            UserPrincipal user = authContext.getCurrentUser();
            if (user == null || !user.admin()) {
                String actor = user == null ? "ANONYMOUS" : user.username();
                auditLogger.record(actor, methodLabel, "DENIED args=" + argSummary);
                throw new NoPermissionException("无管理员权限调用 " + methodLabel + ": actor=" + actor);
            }
            auditLogger.record(user.username(), methodLabel, "ALLOWED args=" + argSummary);
        }

        // 安检通过（或是普通查询）：交给屋里的真业主去执行
        return invokeTarget(method, args);
    }

    // 按方法名前缀区分“只看一眼的查询”和“需要把关的敏感操作”
    private boolean isReadOnlyQuery(String methodName) {
        return methodName.startsWith("contains")
                || methodName.startsWith("is")
                || methodName.startsWith("find")
                || methodName.startsWith("get");
    }

    // 【辅助代码，先不用细看】把方法转交给屋里真业主执行
    private Object invokeTarget(Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(real, args);
        } catch (InvocationTargetException ex) {
            // 反射调用如果报错，会把真正异常包一层，这里把它拆出来原样抛出去
            throw ex.getTargetException();
        }
    }
}
