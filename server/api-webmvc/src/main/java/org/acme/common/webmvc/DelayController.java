package org.acme.common.webmvc;

import org.acme.common.core.model.DelayRequest;
import org.acme.common.core.model.DelayResponse;
import org.acme.common.core.service.DelayService;
import org.acme.common.core.web.ApiPaths;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.BASE)
@CrossOrigin(origins = "${app.cors.allowed-origins:*}")
public class DelayController {

    private final DelayService delayService;

    public DelayController(DelayService delayService) {
        this.delayService = delayService;
    }

    /** Sleeps on the servlet request thread. */
    @PostMapping(ApiPaths.DELAY)
    public DelayResponse delay(@RequestBody DelayRequest request) {
        return delayService.process(request);
    }
}
