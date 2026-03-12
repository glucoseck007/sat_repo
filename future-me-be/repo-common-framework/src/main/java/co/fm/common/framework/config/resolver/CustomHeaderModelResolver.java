package co.fm.common.framework.config.resolver;


import javax.servlet.http.HttpServletRequest;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import javax.validation.constraints.NotNull;
import co.fm.common.framework.util.TextUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.BeanUtils;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;


@Log4j2
public class CustomHeaderModelResolver implements HandlerMethodArgumentResolver {
    @Override
    public boolean supportsParameter(MethodParameter methodParameter) {
        return methodParameter.getParameterAnnotation(CustomHeaderModel.class) != null;
    }

    @Override
    public Object resolveArgument(@NotNull MethodParameter methodParameter,
                                  ModelAndViewContainer modelAndViewContainer,
                                  @NotNull NativeWebRequest nativeWebRequest,
                                  WebDataBinderFactory webDataBinderFactory) throws Exception {
        final Class<?> clz = methodParameter.getParameterType();
        if (clz.isArray()) {
            return null;
        }
        final Object result = BeanUtils.instantiateClass(clz);
        try {
            final HttpServletRequest request = nativeWebRequest.getNativeRequest(HttpServletRequest.class);
            final WebDataBinder binder = webDataBinderFactory.createBinder(nativeWebRequest, null, "");
            if (request != null) {
                final PropertyDescriptor[] propertyDescriptors = BeanUtils.getPropertyDescriptors(clz);
                String propertyName, headerName, headerValue;
                Class<?> propertyType;
                Method propertySetter;
                for (PropertyDescriptor descriptor : propertyDescriptors) {
                    propertyName = descriptor.getName();
                    propertyType = descriptor.getPropertyType();
                    headerName = TextUtil.fromCamelToKebab(propertyName);
                    headerValue = request.getHeader(headerName);
                    if (headerValue != null) {
                        propertySetter = descriptor.getWriteMethod();
                        if (propertySetter != null) {
                            propertySetter.setAccessible(true);
                            propertySetter.invoke(result, binder.convertIfNecessary(headerValue, propertyType));
                        }
                    }
                }
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            log.warn("Cannot set value for target object: '{}'", e.getMessage());
        }
        return result;
    }
}
