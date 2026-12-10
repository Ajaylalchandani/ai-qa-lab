import httpx
import pytest
import ask  

FAKE_REQUEST = httpx.Request("POST", "http://fake")


def test_ask_ollama_parses_response(monkeypatch):
    def fake_post(*args, **kwargs):
        return httpx.Response(
            200,
            json={"response": "A flaky test is unreliable.", "prompt_eval_count": 5, "eval_count": 7},
            request = FAKE_REQUEST,
        )

    monkeypatch.setattr(ask.httpx, "post", fake_post)
    model, answer, tokens_in, tokens_out = ask.ask_ollama("What is a flaky test?")

    assert model == "llama3.2"
    assert answer == "A flaky test is unreliable."  
    assert tokens_in == 5
    assert tokens_out == 7  

def test_askollama_raises_on_server_error(monkeypatch):
    def fake_post(*args, **kwargs):
        return httpx.Response(500, request=FAKE_REQUEST)

    monkeypatch.setattr(ask.httpx, "post", fake_post)

    with pytest.raises(httpx.HTTPStatusError):
        ask.ask_ollama("anything")

def test_ask_ollama_send_the_question(monkeypatch):
    captured = {}
    
    def fake_post(url, json, **kwargs):
        captured["url"] = url
        captured["payload"] = json
        return httpx.Response(
            200,
            json={"response": "ok", "prompt_eval_count": 1, "eval_count": 1 },
            request=FAKE_REQUEST,
        )
    monkeypatch.setattr(ask.httpx, "post", fake_post)
    ask.ask_ollama("what is BDD")

    assert captured["url"] == "http://localhost:11434/api/generate"
    assert captured["payload"]["prompt"] == "what is BDD"
    assert captured["payload"]["stream"] is False