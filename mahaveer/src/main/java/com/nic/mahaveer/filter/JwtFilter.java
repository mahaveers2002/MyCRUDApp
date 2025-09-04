package com.nic.mahaveer.filter;

import com.nic.mahaveer.service.JwtService;
import com.nic.mahaveer.service.MyUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;                                       // for extracting username and validating token.

    @Autowired
    private MyUserDetailsService myUserDetailsService;                   // for loading user details from DB

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {    //the request to the next filtre rand then controller


        // Extracting JWT from Header

        String authHeader = request.getHeader("Authorization");               //Reads the value of the HTTP Authorization header from the incoming request.
        String token = null;                                                     // ---Initializing to null makes it easy to check later
        String username = null;                                                   // --whether a token/username was found.

        if (authHeader != null && authHeader.startsWith("Bearer ")) {             // if true then this follows std bearer token formate
            token = authHeader.substring(7);                            // remove bearer from header
            username = jwtService.extractUsername(token);                         //Calls JwtService to read the username claim from the token payload.
        }


        // Checking if User is Already Authenticated

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {    //successfully extracted the usernam and current request doesn’t already have an authenticated user.
            UserDetails userDetails = myUserDetailsService.loadUserByUsername(username);            //Loading UserDetails


            if (jwtService.validateToken(token, userDetails)) {                                     //Validating Token
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));    //Attach request-specific details (like ip addrese etc)

                SecurityContextHolder.getContext().setAuthentication(authToken);                     //Store authentication in the Security Context
            }
        }


        // Pass control to the next filter or finally to your controller.
        filterChain.doFilter(request, response);
    }
}
