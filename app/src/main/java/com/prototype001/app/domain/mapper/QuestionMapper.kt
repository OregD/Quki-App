package com.prototype001.app.domain.mapper

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.prototype001.app.data.local.entity.QuestionEntity
import com.prototype001.app.domain.enums.ValidationStatus
import com.prototype001.app.domain.model.AnswerOption
import com.prototype001.app.domain.model.DisplayContent
import com.prototype001.app.domain.model.Question

data class QuestionBankValidationReport(
    val validQuestions: List<Question>,
    val validationErrors: List<ValidationError>
)

data class ValidationError(
    val questionId: String,
    val reason: String
)

class QuestionMapper {
    private val gson = Gson()

    fun mapAndValidate(entities: List<QuestionEntity>): QuestionBankValidationReport {
        val validQuestions = mutableListOf<Question>()
        val errors = mutableListOf<ValidationError>()

        entities.forEach { entity ->
            try {
                if (entity.validationStatus != ValidationStatus.VALIDATED) {
                    errors.add(ValidationError(entity.questionId, "Status is not VALIDATED"))
                    return@forEach
                }
                validQuestions.add(parseToDomain(entity))
            } catch (e: Exception) {
                errors.add(ValidationError(entity.questionId, "Parsing failure: ${e.message}"))
            }
        }
        return QuestionBankValidationReport(validQuestions, errors)
    }

    private fun parseToDomain(entity: QuestionEntity): Question {
        return when (entity.questionType.name) {
            "TRACE_LETTER" -> Question.TraceLetter(
                id = entity.questionId,
                blueprintObjectiveId = entity.blueprintObjectiveId,
                objectiveId = entity.objectiveId,
                content = entity.contentData,
                explanation = entity.explanationData,
                sourceEvidence = entity.sourceEvidence
            )
            "ORAL_RESPONSE" -> Question.OralResponse(
                id = entity.questionId,
                blueprintObjectiveId = entity.blueprintObjectiveId,
                objectiveId = entity.objectiveId,
                content = entity.contentData,
                explanation = entity.explanationData,
                sourceEvidence = entity.sourceEvidence
            )
            "SHORT_ANSWER" -> {
                val ruleJson = gson.fromJson(entity.answerRuleData, JsonObject::class.java)
                val acceptedArray = ruleJson?.getAsJsonArray("accepted")
                val acceptedList = mutableListOf<String>()
                acceptedArray?.forEach {
                    acceptedList.add(it.asString)
                }
                Question.ShortAnswer(
                    id = entity.questionId,
                    blueprintObjectiveId = entity.blueprintObjectiveId,
                    objectiveId = entity.objectiveId,
                    content = entity.contentData,
                    explanation = entity.explanationData,
                    sourceEvidence = entity.sourceEvidence,
                    acceptedAnswers = acceptedList
                )
            }
            else -> { // Default to Multiple Choice
                val ruleJson = gson.fromJson(entity.answerRuleData, JsonObject::class.java)

                val optionsList = mutableListOf<AnswerOption>()
                var correctOptId = ""

                if (ruleJson?.has("correctOptionId") == true) {
                    correctOptId = ruleJson.get("correctOptionId").asString
                    val optionsArray = ruleJson.getAsJsonArray("options")
                    optionsArray?.forEach { elem ->
                        if (elem.isJsonObject) {
                            val obj = elem.asJsonObject
                            val optId = obj.get("optionId").asString
                            val optText = obj.get("text").asString
                            optionsList.add(AnswerOption(optId, DisplayContent(optId, optText, null)))
                        }
                    }
                } else {
                    // Legacy string array format
                    val optionsArray = ruleJson?.getAsJsonArray("options")
                    val correctIndex = ruleJson?.get("correctIndex")?.asInt ?: 0
                    optionsArray?.forEachIndexed { i, element ->
                        val optId = "opt_$i"
                        optionsList.add(AnswerOption(optId, DisplayContent(optId, element.asString, null)))
                        if (i == correctIndex) {
                            correctOptId = optId
                        }
                    }
                }

                Question.MultipleChoice(
                    id = entity.questionId,
                    blueprintObjectiveId = entity.blueprintObjectiveId,
                    objectiveId = entity.objectiveId,
                    content = entity.contentData,
                    explanation = entity.explanationData,
                    sourceEvidence = entity.sourceEvidence,
                    options = optionsList,
                    correctOptionId = correctOptId
                )
            }
        }
    }
}