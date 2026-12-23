from loadtest.server_api import DelayRequest, DelayResponse


def test_request_serializes_camel_case():
    assert DelayRequest(timeout_ms=250).to_json() == '{"timeoutMs":250}'


def test_response_parses_spring_json():
    raw = (
        '{"requestedTimeoutMs":300,"timeIn":"2026-12-23T01:13:57.716788834Z",'
        '"timeOut":"2026-12-23T01:13:58.018961335Z","processingTimeMs":302,"thread":"http-nio-8080-exec-2"}'
    )
    response = DelayResponse.model_validate_json(raw)
    assert response.processing_time_ms == 302
    assert response.thread == "http-nio-8080-exec-2"
    assert response.time_out > response.time_in
