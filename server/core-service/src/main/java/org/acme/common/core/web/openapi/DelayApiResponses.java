package org.acme.common.core.web.openapi;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.acme.common.core.model.DelayResponse;
import org.springframework.http.ProblemDetail;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

/** Responses every delay endpoint can return; put it on each delay handler method. */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ApiResponses({
        @ApiResponse(responseCode = "200", description = ApiDocs.DELAY_COMPLETED,
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = DelayResponse.class))),
        @ApiResponse(responseCode = "400", description = ApiDocs.INVALID_REQUEST,
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ProblemDetail.class)))
})
public @interface DelayApiResponses {
}
