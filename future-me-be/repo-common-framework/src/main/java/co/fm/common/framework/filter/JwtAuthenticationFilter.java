package co.fm.common.framework.filter;

import co.fm.common.framework.util.JwtInternalPublicUtil;
import co.fm.common.framework.util.JwtPublicUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtPublicUtil jwtPublicUtil;
    private final JwtInternalPublicUtil jwtInternalPublicUtil;

    @Autowired
    public JwtAuthenticationFilter(JwtPublicUtil jwtPublicUtil, JwtInternalPublicUtil jwtInternalPublicUtil) {
        this.jwtPublicUtil = jwtPublicUtil;
        this.jwtInternalPublicUtil = jwtInternalPublicUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // Xác thực token nội bộ
        // Lấy token nội bộ từ header X-Internal-Token
        String internalToken = request.getHeader("X-Internal-Token");
        if (internalToken == null) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Missing internal token");
            return;
        }

        if (jwtInternalPublicUtil.isTokenExpired(internalToken)) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Internal token is invalid or expired");
            return;
        }

        // Lấy token từ header Authorization
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String userToken = authHeader.substring(7);

            // Xác thực token người dùng
            if (jwtPublicUtil.isTokenExpired(userToken)) {
                response.sendError(HttpStatus.UNAUTHORIZED.value(), "User token is expired or invalid");
                return;
            }

            // Nếu token hợp lệ, bạn có thể thiết lập thông tin xác thực (Authentication) cho người dùng vào SecurityContext
            // Ví dụ:
            String username = jwtPublicUtil.getUsernameFromToken(userToken);
            String role = jwtPublicUtil.getRoleFromToken(userToken);
            SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);

            // Thiết lập Authentication cho người dùng vào SecurityContext
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(username, null, Collections.singletonList(authority));

            SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        }
        // Cho phép request đi tiếp vào chuỗi filter
        filterChain.doFilter(request, response);
    }
}
