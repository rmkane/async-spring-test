from loadtest.targets import (
    ALL,
    TARGETS,
    Server,
    Strategy,
    Target,
    resolve_selection,
    target_url,
)


def test_target_enum_covers_every_server_and_strategy():
    expected = {f"{server}-{strategy}" for server in Server for strategy in Strategy}
    assert {t.value for t in Target} == expected
    assert set(TARGETS) == set(Target)


def test_one_default_per_server():
    defaults = [t for t, info in TARGETS.items() if info.is_default]
    assert defaults == [Target.WEBMVC_BLOCKING, Target.WEBFLUX_NON_BLOCKING]
    assert TARGETS[Target.WEBFLUX_NON_BLOCKING].label == "WebFlux · non-blocking (default)"


def test_url_uses_strategy_path():
    assert (
        target_url(Target.WEBMVC_VIRTUAL_THREADS, "http://h:8080/")
        == "http://h:8080/api/delay/virtual-threads"
    )


def test_resolve_selection():
    assert len(resolve_selection(ALL)) == 6
    assert resolve_selection("webflux") == [
        Target.WEBFLUX_BLOCKING,
        Target.WEBFLUX_VIRTUAL_THREADS,
        Target.WEBFLUX_NON_BLOCKING,
    ]
    assert resolve_selection("webmvc-non-blocking") == [Target.WEBMVC_NON_BLOCKING]
