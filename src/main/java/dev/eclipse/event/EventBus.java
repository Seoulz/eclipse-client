package dev.eclipse.event;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class EventBus {

    private static final Comparator<Invocation> BY_PRIORITY =
            Comparator.comparingInt(i -> i.descriptor.priority.ordinal());

    private final CopyOnWriteArrayList<Object> subscribers = new CopyOnWriteArrayList<>();
    private final ConcurrentHashMap<Class<?>, List<HandlerDescriptor>> handlerCache = new ConcurrentHashMap<>();

    public void subscribe(Object listener) {
        Objects.requireNonNull(listener, "listener");
        if (!subscribers.contains(listener)) {
            subscribers.add(listener);
        }
    }

    public void unsubscribe(Object listener) {
        if (listener != null) {
            subscribers.remove(listener);
        }
    }

    public void post(Event event) {
        Objects.requireNonNull(event, "event");
        List<Invocation> invocations = new ArrayList<>();
        for (Object subscriber : subscribers) {
            for (HandlerDescriptor descriptor : handlersForClass(subscriber.getClass())) {
                if (descriptor.eventType.isInstance(event)) {
                    invocations.add(new Invocation(subscriber, descriptor));
                }
            }
        }
        invocations.sort(BY_PRIORITY);
        for (Invocation invocation : invocations) {
            if (event.isCancelled()) {
                break;
            }
            try {
                invocation.descriptor.method.invoke(invocation.subscriber, event);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException re) {
                    throw re;
                }
                if (cause instanceof Error err) {
                    throw err;
                }
                throw new RuntimeException(cause);
            }
        }
    }

    private List<HandlerDescriptor> handlersForClass(Class<?> type) {
        return handlerCache.computeIfAbsent(type, EventBus::discoverHandlers);
    }

    private static List<HandlerDescriptor> discoverHandlers(Class<?> type) {
        List<HandlerDescriptor> list = new ArrayList<>();
        for (Method method : type.getDeclaredMethods()) {
            EventHandler ann = method.getAnnotation(EventHandler.class);
            if (ann == null) {
                continue;
            }
            if (Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            Class<?>[] params = method.getParameterTypes();
            if (params.length != 1 || !Event.class.isAssignableFrom(params[0])) {
                continue;
            }
            method.setAccessible(true);
            Class<? extends Event> eventType = params[0].asSubclass(Event.class);
            list.add(new HandlerDescriptor(method, ann.priority(), eventType));
        }
        list.sort(Comparator.comparingInt(h -> h.priority.ordinal()));
        return List.copyOf(list);
    }

    private static final class HandlerDescriptor {
        final Method method;
        final EventHandler.Priority priority;
        final Class<? extends Event> eventType;

        HandlerDescriptor(Method method, EventHandler.Priority priority, Class<? extends Event> eventType) {
            this.method = method;
            this.priority = priority;
            this.eventType = eventType;
        }
    }

    private static final class Invocation {
        final Object subscriber;
        final HandlerDescriptor descriptor;

        Invocation(Object subscriber, HandlerDescriptor descriptor) {
            this.subscriber = subscriber;
            this.descriptor = descriptor;
        }
    }
}
