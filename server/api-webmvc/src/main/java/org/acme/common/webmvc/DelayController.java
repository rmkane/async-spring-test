package org.acme.common.webmvc;

import org.acme.common.core.model.DelayRequest;
import org.acme.common.core.model.DelayResponse;
import org.acme.common.core.service.DelayService;
import org.acme.common.core.web.ApiPaths;
import org.acme.common.core.web.openapi.ApiDocs;
import org.acme.common.core.web.openapi.DelayApiResponses;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(ApiPaths.BASE)
@CrossOrigin(origins = "${app.cors.allowed-origins:*}")
@Tag(name = ApiDocs.DELAY_TAG)
public class DelayController {

    private final DelayService delayService;

    public DelayController(DelayService delayService) {
        this.delayService = delayService;
    }

    @Operation(
            operationId = "delay",
            summary = "Wait, blocking a Tomcat request thread",
            description = """
                    Sleeps on the servlet request thread for `timeoutMs`. The thread is held \
                    for the whole delay, so at most `server.tomcat.threads.max` (default 200) \
                    requests are served at once; the rest queue.""")
    @DelayApiResponses
    @PostMapping(ApiPaths.DELAY)
    public DelayResponse delay(@RequestBody DelayRequest request) {
        return delayService.process(request);
    }
}
