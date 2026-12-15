package com.javasharks.escapethespecs.exception;

/** La respuesta indica una pregunta distinta de la actual (SPEC-012, CLR-002). */
public class QuestionNotCurrentException extends RuntimeException {

    private final String requestedQuestionId;
    private final String currentQuestionId;

    public QuestionNotCurrentException(String requestedQuestionId, String currentQuestionId) {
        super("La pregunta " + requestedQuestionId + " no es la pregunta actual. La pregunta actual es "
                + currentQuestionId + ".");
        this.requestedQuestionId = requestedQuestionId;
        this.currentQuestionId = currentQuestionId;
    }

    public String getRequestedQuestionId() {
        return requestedQuestionId;
    }

    public String getCurrentQuestionId() {
        return currentQuestionId;
    }
}
