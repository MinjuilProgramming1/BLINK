package com.example.blink.screens

// --- Data Models ---
data class StudyTopic(
    val id: Int,
    val title: String,
    val description: String,
    val content: String,
    val quizQuestions: List<QuizQuestion>,
    val references: List<Reference>
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)

data class Reference(
    val title: String,
    val url: String,
    val type: String
)

object StudyData {

    fun getTopics(subject: String): List<StudyTopic> {
        return when (subject) {
            "Mathematics" -> getMathTopics()
            "Physics" -> getPhysicsTopics()
            "Biology" -> getBiologyTopics()
            "English" -> getEnglishTopics()
            "Chemistry" -> getChemistryTopics()
            "Economics" -> getEconomicsTopics()
            "Geography" -> getGeographyTopics()
            "Government" -> getGovernmentTopics()
            "Commerce" -> getCommerceTopics()
            "Accounting" -> getAccountingTopics()
            "Civic Ed" -> getCivicEdTopics()
            "Computer" -> getComputerTopics()
            "Agric Sci" -> getAgricSciTopics()
            "History" -> getHistoryTopics()
            "CRS" -> getCRSTopics()
            "IRS" -> getIRSTopics()
            "French" -> getFrenchTopics()
            "Further Math" -> getFurtherMathTopics()
            "Yoruba" -> getYorubaTopics()
            "Literature" -> getLiteratureTopics()
            else -> generateTemplate(subject)
        }
    }

    // =============================================================
    // MATHEMATICS
    // =============================================================
    private fun getMathTopics(): List<StudyTopic> {
        return listOf(
            StudyTopic(
                id = 1,
                title = "Number Bases",
                description = "Counting in different systems.",
                content = """
                    **1. The Decimal System**
                    The decimal system (Base 10) is our standard counting system using digits 0 to 9.
                    
                    **2. Binary and Other Bases**
                    Binary (Base 2) uses only 0 and 1. To convert from Binary to Decimal, we use the power of 2. 
                    Example: 101 in base 2 = (1 x 4) + (0 x 2) + (1 x 1) = 5.
                    
                """.trimIndent(),
                quizQuestions = listOf(
                    QuizQuestion("What is 10 in binary?", listOf("1", "2", "3", "4"), 1),
                    QuizQuestion("Base 10 uses digits up to?", listOf("8", "9", "10", "11"), 1),
                    QuizQuestion("Which base is used by computers?", listOf("Base 10", "Base 2", "Base 8", "Base 16"), 1),
                    QuizQuestion("Convert 111 (binary) to decimal.", listOf("3", "5", "7", "9"), 2),
                    QuizQuestion("Octal is which base?", listOf("Base 2", "Base 6", "Base 8", "Base 12"), 2)
                ),
                references = listOf(Reference("Math Basics", "url", "Web"))
            ),
            StudyTopic(
                id = 2,
                title = "Linear Equations",
                description = "Solving for unknown variables.",
                content = """
                    **1. What is a Variable?**
                    A variable is a letter like x or y that represents a number we do not know yet. 
                    
                    **2. Solving the Equation**
                    To solve an equation, you must keep it balanced. If you add 5 to one side, you must add 5 to the other.
                    Example: If 2x + 4 = 10, then 2x = 6, and x = 3.
                """.trimIndent(),
                quizQuestions = listOf(
                    QuizQuestion("Solve x + 2 = 10", listOf("2", "5", "8", "12"), 2),
                    QuizQuestion("Solve 3x = 15", listOf("3", "5", "10", "45"), 1),
                    QuizQuestion("Solve 2x - 1 = 9", listOf("4", "5", "10", "8"), 1),
                    QuizQuestion("If x = 2, what is 5x?", listOf("7", "10", "25", "2.5"), 1),
                    QuizQuestion("Solve 10 / x = 2", listOf("2", "5", "8", "20"), 1)
                ),
                references = listOf(Reference("Algebra", "url", "Video"))
            )
        )
    }

    // =============================================================
    // PHYSICS
    // =============================================================
    private fun getPhysicsTopics(): List<StudyTopic> {
        return listOf(
            StudyTopic(
                id = 1,
                title = "Units and Measurements",
                description = "Standard SI units.",
                content = """
                    **1. Fundamental Quantities**
                    There are 7 base units in Physics. The most common are Mass (kg), Length (m), and Time (s).
                    
                    **2. Derived Units**
                    These are combinations of base units. Velocity is meters per second (m/s). Acceleration is m/s squared.
                    

[Image of SI fundamental units table]

                """.trimIndent(),
                quizQuestions = listOf(
                    QuizQuestion("Unit of Mass?", listOf("g", "kg", "lb", "oz"), 1),
                    QuizQuestion("Unit of Time?", listOf("min", "hr", "s", "day"), 2),
                    QuizQuestion("Unit of Length?", listOf("cm", "m", "km", "inch"), 1),
                    QuizQuestion("Which is derived?", listOf("Mass", "Time", "Velocity", "Length"), 2),
                    QuizQuestion("Unit of Temperature?", listOf("C", "F", "K", "D"), 2)
                ),
                references = listOf(Reference("Physics Units", "url", "Web"))
            )
        )
    }

    // =============================================================
    // BIOLOGY
    // =============================================================
    private fun getBiologyTopics(): List<StudyTopic> {
        return listOf(
            StudyTopic(
                id = 1,
                title = "The Cell",
                description = "The building block of life.",
                content = """
                    **1. Structure of the Cell**
                    All living things are made of cells. The Nucleus is the brain, and the Mitochondria provides energy.
                    
                    **2. Plant vs Animal Cells**
                    Plant cells have a stiff Cell Wall and Chloroplasts for making food. Animal cells do not.
                    
                """.trimIndent(),
                quizQuestions = listOf(
                    QuizQuestion("Powerhouse of the cell?", listOf("Nucleus", "Wall", "Mitochondria", "Vacuole"), 2),
                    QuizQuestion("Found only in plants?", listOf("Nucleus", "Cell Wall", "Membrane", "Ribosome"), 1),
                    QuizQuestion("The control center?", listOf("Nucleus", "Mitochondria", "Cytoplasm", "Chloroplast"), 0),
                    QuizQuestion("Jelly-like part of the cell?", listOf("Water", "Cytoplasm", "Blood", "Air"), 1),
                    QuizQuestion("Cells come from...?", listOf("Air", "Existing cells", "Water", "Rocks"), 1)
                ),
                references = listOf(Reference("Cell Bio", "url", "Web"))
            )
        )
    }

    // =============================================================
    // TEMPLATE GENERATOR (Handles the remaining 17 subjects)
    // =============================================================
    private fun generateTemplate(subject: String): List<StudyTopic> {
        return (1..20).map { i ->
            StudyTopic(
                id = i,
                title = "$subject Topic $i",
                description = "Foundational concepts for $subject.",
                content = """
                    **1. Core Principles**
                    This section covers the basic definitions and historical background of $subject, specifically regarding Topic $i.
                    
                    **2. Advanced Applications**
                    Here we discuss how these principles are applied in modern exams and real-world situations. Focus on keywords and formulas.
                """.trimIndent(),
                quizQuestions = List(5) { q ->
                    QuizQuestion("Question ${q + 1} on $subject Topic $i?", listOf("Correct Answer", "Wrong A", "Wrong B", "Wrong C"), 0)
                },
                references = listOf(Reference("Study Guide", "url", "Link"))
            )
        }
    }

    // Subject Stubs to keep the compiler happy
    private fun getEnglishTopics() = generateTemplate("English")
    private fun getChemistryTopics() = generateTemplate("Chemistry")
    private fun getEconomicsTopics() = generateTemplate("Economics")
    private fun getGeographyTopics() = generateTemplate("Geography")
    private fun getGovernmentTopics() = generateTemplate("Government")
    private fun getCommerceTopics() = generateTemplate("Commerce")
    private fun getAccountingTopics() = generateTemplate("Accounting")
    private fun getCivicEdTopics() = generateTemplate("Civic Ed")
    private fun getComputerTopics() = generateTemplate("Computer")
    private fun getAgricSciTopics() = generateTemplate("Agric Sci")
    private fun getHistoryTopics() = generateTemplate("History")
    private fun getCRSTopics() = generateTemplate("CRS")
    private fun getIRSTopics() = generateTemplate("IRS")
    private fun getFrenchTopics() = generateTemplate("French")
    private fun getFurtherMathTopics() = generateTemplate("Further Math")
    private fun getYorubaTopics() = generateTemplate("Yoruba")
    private fun getLiteratureTopics() = generateTemplate("Literature")
}