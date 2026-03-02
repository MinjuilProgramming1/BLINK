package com.example.blink.screens

data class Subject(
    val id: String,
    val name: String,
    val icon: String,
    val topics: List<Topic>
)

data class Topic(
    val id: String,
    val title: String,
    val youtubeVideoId: String
)

object StudyData {
    val subjects = listOf(
        Subject("math", "Mathematics", "➗", listOf(
            Topic("m1", "Solving Quadratic Equations", "ZmFJ2fsDKnI"), // Khan Academy
            Topic("m2", "Introduction to Differentiation", "S.lO_KgTBzzM"), // Khan Academy
            Topic("m3", "Integration Basics", "rfG8y3sKQdk") // Khan Academy
        )),
        Subject("eng", "English Language", "📚", listOf(
            Topic("e1", "How to Write an Essay", "8jo9LkxXyQo"),
            Topic("e2", "Parts of Speech", "w5gv8i0qbgc") // English with Lucy
        )),
        Subject("phy", "Physics", "⚛️", listOf(
            Topic("p1", "Newton's Laws of Motion", "kKKM8Y-u7ds"), // CrashCourse
            Topic("p2", "Simple Harmonic Motion", "dB0WgP4nlfs") // Khan Academy
        )),
        Subject("chem", "Chemistry", "🧪", listOf(
            Topic("c1", "Introduction to Organic Chemistry", "CkP7ZZCFqUw"), // Khan Academy
            Topic("c2", "Electrochemistry Basics", "S4Y9nVwzq5M")
        )),
        Subject("bio", "Biology", "🧬", listOf(
            Topic("b1", "The Cell Structure", "URUJD5NEXC8"), // Khan Academy
            Topic("b2", "Introduction to Genetics", "ehbb-MHCHSY") // CrashCourse
        )),
        Subject("econs", "Economics", "📈", listOf(
            Topic("ec1", "Supply and Demand Explained", "oLjmACbHlos"),
            Topic("ec2", "Market Structures", "CRQpcPsBfbQ")
        )),
        Subject("lit", "Literature", "🎭", listOf(
            Topic("l1", "Understanding Prose and Poetry", "pcAO2I7ax3U"),
            Topic("l2", "Literary Devices", "sZSbHiGKiBw")
        )),
        Subject("govt", "Government", "🏛️", listOf(
            Topic("g1", "Structure of Government", "yTlOeG-bKec"),
            Topic("g2", "Constitutional Development", "fwNtZL0PFAA")
        )),
        Subject("geo", "Geography", "🌍", listOf(
            Topic("geo1", "Map Reading Basics", "zAfBQKlr2Wk"),
            Topic("geo2", "Climate and Vegetation", "VYVqGqQ_7-k")
        )),
        Subject("acct", "Accounting", "📒", listOf(
            Topic("a1", "Double Entry Principle", "C-yuJnl0E"),
            Topic("a2", "The Accounting Equation", "f_Y-uJnl0E")
        )),
        Subject("comm", "Commerce", "🏪", listOf(
            Topic("co1", "Trade and Aids to Trade", "fYqDdLqT_AE"),
            Topic("co2", "Business Organizations", "JvGKs5Rq0yA")
        )),
        Subject("agric", "Agriculture", "🚜", listOf(
            Topic("ag1", "Crop Production Systems", "iGMHViKZ_as"),
            Topic("ag2", "Animal Husbandry", "P3W9GgV6Mok")
        )),
        Subject("civic", "Civic Education", "🗳️", listOf(
            Topic("civ1", "Values and Norms", "Qw9y9L-k-1E"),
            Topic("civ2", "Human Rights", "OIXDtLjVKvE")
        )),
        Subject("fmath", "Further Maths", "🧮", listOf(
            Topic("fm1", "Polynomials", "uPxL39Gmh_g"),
            Topic("fm2", "Matrices Introduction", "dB8_4f7zL_0")
        )),
        Subject("tech", "Tech. Drawing", "📐", listOf(
            Topic("td1", "Orthographic Projection", "NHD_fLw2Hlg"),
            Topic("td2", "Isometric Drawing", "5pVhLJ9-OAo")
        )),
        Subject("data", "Data Processing", "💻", listOf(
            Topic("dp1", "ICT Basics", "1AcowU5agyo"),
            Topic("dp2", "Database Management", "wPQli-9nXEE")
        )),
        Subject("market", "Marketing", "📢", listOf(
            Topic("mk1", "The Marketing Mix 4Ps", "McoS0vBhqcg"),
            Topic("mk2", "Consumer Behaviour", "iY1I2gZLJ1Q")
        )),
        Subject("french", "French", "🇫🇷", listOf(
            Topic("fr1", "French Greetings", "5QDoLW-lvdk"),
            Topic("fr2", "Basic Conjugation", "EU0GZTVQOKQ")
        )),
        Subject("crk", "CRK", "✝️", listOf(
            Topic("crk1", "The Creation Story", "teu7BCZkY9M"),
            Topic("crk2", "The Ten Commandments", "b9J_0fOPkCs")
        ))
    )
}