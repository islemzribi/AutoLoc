package tn.esprit.autoloc.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * Aspect transversal de journalisation et de mesure de performance
 * appliqué aux méthodes publiques des services métier.
 */
@Aspect
@Component
@Slf4j
public class ServiceLoggingAspect {

    /**
     * Pointcut commun : toutes les méthodes publiques des classes du paquet
     * tn.esprit.autoloc.service.impl et de ses sous-paquets.
     */
    @Pointcut("execution(public * tn.esprit.autoloc.service.impl..*(..))")
    public void serviceMethods() {
    }

    @Before("serviceMethods()")
    public void avantExecution(JoinPoint joinPoint) {
        log.info("[AOP][@Before] Début de l'exécution de {} | arguments={}",
                methodName(joinPoint), formatArgs(joinPoint.getArgs()));
    }

    @After("serviceMethods()")
    public void apresExecution(JoinPoint joinPoint) {
        log.info("[AOP][@After] Fin de l'exécution de {} (succès ou exception)",
                methodName(joinPoint));
    }

    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void apresRetour(JoinPoint joinPoint, Object result) {
        log.info("[AOP][@AfterReturning] {} a retourné : {}",
                methodName(joinPoint), result);
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void apresException(JoinPoint joinPoint, Throwable exception) {
        log.error("[AOP][@AfterThrowing] {} a levé {} : {}",
                methodName(joinPoint),
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }

    @Around("serviceMethods()")
    public Object mesurerDuree(ProceedingJoinPoint joinPoint) throws Throwable {
        long debutNano = System.nanoTime();
        try {
            Object resultat = joinPoint.proceed();
            log.info("[AOP][@Around] {} exécutée en {} ms",
                    methodName(joinPoint), dureeEnMs(debutNano));
            return resultat;
        } catch (Throwable exception) {
            log.warn("[AOP][@Around] {} interrompue après {} ms",
                    methodName(joinPoint), dureeEnMs(debutNano));
            throw exception;
        }
    }

    private String methodName(JoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName() + "()";
    }

    private long dureeEnMs(long debutNano) {
        return (System.nanoTime() - debutNano) / 1_000_000;
    }

    private String formatArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "aucun";
        }
        String texte = Arrays.deepToString(args);
        return texte.length() <= 300 ? texte : texte.substring(0, 300) + "...";
    }
}
