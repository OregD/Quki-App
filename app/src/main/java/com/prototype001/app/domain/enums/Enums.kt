package com.prototype001.app.domain.enums

enum class SourceType { STUDENT_BOOK, TEACHER_GUIDE }
enum class ObjectiveSourceType { OFFICIAL_EXPLICIT, DERIVED_ASSESSMENT }
enum class ValidationStatus { DRAFT, GENERATED, VALIDATED, REJECTED }
enum class QuestionType { MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER, ORAL_RESPONSE, MATCHING, IMAGE_CHOICE, AUDIO_CHOICE, TRACE_LETTER }
enum class Representation { TEXT, IMAGE, AUDIO, IMAGE_TEXT, AUDIO_TEXT }
enum class Difficulty { EASY, MEDIUM, HARD }
enum class StepType { OFFICIAL_CURRICULUM, DERIVED_SCAFFOLDING }
enum class EvaluationStatus { PENDING, EVALUATED, MANUAL_GRADING_REQUIRED }