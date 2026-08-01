package com.example.data.repository

import com.example.data.models.EducationLevel
import com.example.data.models.QuizQuestion
import com.example.data.models.SubjectInfo

class CurriculumRepository {

    fun getSubjectsByLevel(level: EducationLevel): List<SubjectInfo> {
        return when (level) {
            EducationLevel.PRIMARY -> listOf(
                SubjectInfo(
                    id = "p_math",
                    name = "Primary Mathematics",
                    category = EducationLevel.PRIMARY,
                    code = "MATH",
                    description = "Fractions, Numbers, Basic Geometry, Measurements, and Problem Solving.",
                    iconName = "Calculate",
                    topics = listOf("Fractions & Decimals", "Shapes & Geometry", "Addition & Subtraction", "Money & Currency (GHS)")
                ),
                SubjectInfo(
                    id = "p_eng",
                    name = "English Language",
                    category = EducationLevel.PRIMARY,
                    code = "ENG",
                    description = "Reading comprehension, Phonics, Spelling, Grammar, and Creative Writing.",
                    iconName = "MenuBook",
                    topics = listOf("Parts of Speech", "Reading Comprehension", "Spelling & Vocabulary", "Punctuation")
                ),
                SubjectInfo(
                    id = "p_sci",
                    name = "Science & Technology",
                    category = EducationLevel.PRIMARY,
                    code = "SCI",
                    description = "Living things, Plants, Energy, Weather, Forces, and Materials.",
                    iconName = "Science",
                    topics = listOf("Plants & Animals", "States of Matter", "Light & Sound", "Basic Health & Hygiene")
                ),
                SubjectInfo(
                    id = "p_owop",
                    name = "Our World Our People",
                    category = EducationLevel.PRIMARY,
                    code = "OWOP",
                    description = "Ghanaian culture, Citizenship, History, Family, and Environment.",
                    iconName = "Public",
                    topics = listOf("Ghanaian Heritage", "Community Helpers", "National Symbols", "Environmental Care")
                ),
                SubjectInfo(
                    id = "p_ict",
                    name = "Computing / ICT",
                    category = EducationLevel.PRIMARY,
                    code = "ICT",
                    description = "Computer parts, typing skills, basic software, and internet safety.",
                    iconName = "Computer",
                    topics = listOf("Parts of a Computer", "Using Keyboard & Mouse", "Drawing Software", "Safe Internet")
                )
            )

            EducationLevel.JHS -> listOf(
                SubjectInfo(
                    id = "jhs_math",
                    name = "JHS Mathematics (BECE)",
                    category = EducationLevel.JHS,
                    code = "MATH",
                    description = "Algebra, Vectors, Geometry, Sets, Statistics, and Word Problems.",
                    iconName = "Functions",
                    topics = listOf("Sets & Venn Diagrams", "Linear Equations", "Plane Geometry", "Statistics & Probability", "Transformation")
                ),
                SubjectInfo(
                    id = "jhs_sci",
                    name = "Integrated Science",
                    category = EducationLevel.JHS,
                    code = "INT_SCI",
                    description = "Cells, Matter, Farming, Electricity, Digestive System, and Chemical Reactions.",
                    iconName = "Biotech",
                    topics = listOf("Cell Structure", "Acids, Bases & Salts", "Magnetism & Electricity", "Soil Conservation")
                ),
                SubjectInfo(
                    id = "jhs_eng",
                    name = "English Language",
                    category = EducationLevel.JHS,
                    code = "ENG",
                    description = "Grammar rules, Literature in English, Letter writing, and Comprehension.",
                    iconName = "FormatQuote",
                    topics = listOf("Formal & Informal Letters", "Direct & Indirect Speech", "Summary Writing", "Selected Ghanaian Poems")
                ),
                SubjectInfo(
                    id = "jhs_soc",
                    name = "Social Studies",
                    category = EducationLevel.JHS,
                    code = "SOC",
                    description = "Governance, Population, Culture, Entrepreneurship, and West African History.",
                    iconName = "AccountBalance",
                    topics = listOf("Independence of Ghana", "Constitution & Democracy", "Resource Management", "Conflict Resolution")
                ),
                SubjectInfo(
                    id = "jhs_career",
                    name = "Career Technology",
                    category = EducationLevel.JHS,
                    code = "CTEC",
                    description = "Food & Nutrition, Technical Drawing, Woodwork, Sewing, and Design.",
                    iconName = "Handyman",
                    topics = listOf("Food Preservation", "Basic Technical Drawing", "Materials & Tools", "Garment Making")
                ),
                SubjectInfo(
                    id = "jhs_lang",
                    name = "Ghanaian Language (Twi/Ga/Ewe)",
                    category = EducationLevel.JHS,
                    code = "GH_LANG",
                    description = "Proverbs, Customs, Oral literature, Grammar, and Translation.",
                    iconName = "Translate",
                    topics = listOf("Proverbs & Idioms", "Rites of Passage", "Clan Systems", "Translation Skills")
                )
            )

            EducationLevel.SHS -> listOf(
                SubjectInfo(
                    id = "shs_core_math",
                    name = "Core Mathematics (WASSCE)",
                    category = EducationLevel.SHS,
                    code = "C_MATH",
                    description = "Logarithms, Trigonometry, Quadratic Graphs, Sequences, Matrices, and Mensuration.",
                    iconName = "Calculate",
                    topics = listOf("Quadratic Equations", "Trigonometry & Bearings", "Circle Theorems", "Statistics & Histograms", "Matrices & Vectors")
                ),
                SubjectInfo(
                    id = "shs_int_sci",
                    name = "Integrated Science",
                    category = EducationLevel.SHS,
                    code = "INT_SCI",
                    description = "Biology, Physics, Chemistry, and Agriculture for WASSCE candidates.",
                    iconName = "Science",
                    topics = listOf("Genetics & Heredity", "Organic Chemistry", "Work, Power & Energy", "Agricultural Systems")
                ),
                SubjectInfo(
                    id = "shs_eng",
                    name = "English Language (WASSCE)",
                    category = EducationLevel.SHS,
                    code = "ENG",
                    description = "Comprehension, Essay writing, Summary passages, and Lexis & Structure.",
                    iconName = "EditNote",
                    topics = listOf("Article Writing", "Lexis & Structure Rules", "Summary Writing Techniques", "Oral English Phonetics")
                ),
                SubjectInfo(
                    id = "shs_soc",
                    name = "Social Studies",
                    category = EducationLevel.SHS,
                    code = "SOC",
                    description = "Self-identity, Socio-economic development, Tourism, and International Relations.",
                    iconName = "Groups",
                    topics = listOf("Youth & National Development", "Science & Technology", "Ghana's Foreign Policy", "Environmental Degradation")
                ),
                SubjectInfo(
                    id = "shs_phy",
                    name = "Physics (Elective)",
                    category = EducationLevel.SHS,
                    code = "PHY",
                    description = "Mechanics, Electricity, Waves, Optics, Thermodynamics, and Atomic Physics.",
                    iconName = "Bolt",
                    topics = listOf("Newton's Laws of Motion", "Electric Circuits & Ohm's Law", "Wave Optics", "Radioactivity & Nuclear")
                ),
                SubjectInfo(
                    id = "shs_chem",
                    name = "Chemistry (Elective)",
                    category = EducationLevel.SHS,
                    code = "CHEM",
                    description = "Atomic Structure, Chemical Bonding, Stoichiometry, Thermodynamics, Organic Reactions.",
                    iconName = "Biotech",
                    topics = listOf("Mole Concept & Titration", "Periodic Table Trends", "Hydrocarbons & Polymers", "Electrochemistry")
                ),
                SubjectInfo(
                    id = "shs_e_math",
                    name = "Elective Mathematics",
                    category = EducationLevel.SHS,
                    code = "E_MATH",
                    description = "Calculus (Differentiation & Integration), Vectors, Polynomials, Mechanics, Dynamics.",
                    iconName = "Polymer",
                    topics = listOf("Limits & Differentiation", "Integration Techniques", "Binomial Theorem", "Probability Distributions")
                )
            )

            EducationLevel.TVET -> listOf(
                SubjectInfo(
                    id = "tvet_elec",
                    name = "Electrical Engineering Tech",
                    category = EducationLevel.TVET,
                    code = "ELEC",
                    description = "Wiring diagrams, Motor controls, Transformers, Circuit breakers, Safety.",
                    iconName = "ElectricalServices",
                    topics = listOf("Domestic & Industrial Wiring", "Transformer Principles", "Electrical Safety Standards", "Solar PV Systems")
                ),
                SubjectInfo(
                    id = "tvet_tech_draw",
                    name = "Technical Drawing & CAD",
                    category = EducationLevel.TVET,
                    code = "DRAW",
                    description = "Orthographic projections, Isometric drawing, Computer Aided Design basics.",
                    iconName = "Architecture",
                    topics = listOf("Orthographic Projection", "Isometric & Oblique Views", "Building Details", "AutoCAD Fundamentals")
                ),
                SubjectInfo(
                    id = "tvet_auto",
                    name = "Automotive Engineering",
                    category = EducationLevel.TVET,
                    code = "AUTO",
                    description = "Engine mechanics, Transmission systems, Brakes, Diagnostics, Fuel injection.",
                    iconName = "DirectionsCar",
                    topics = listOf("4-Stroke Engine Principles", "Braking & ABS Systems", "Electronic Fuel Injection", "Transmission Gears")
                ),
                SubjectInfo(
                    id = "tvet_cater",
                    name = "Hospitality & Culinary Arts",
                    category = EducationLevel.TVET,
                    code = "CATER",
                    description = "Food safety, Meal planning, Commercial kitchen management, Ghanaian gastronomy.",
                    iconName = "Restaurant",
                    topics = listOf("Food Hygiene & Sanitation", "Quantity Cookery", "Ghanaian Local Dishes", "Menu Planning & Costing")
                )
            )

            EducationLevel.UNIVERSITY -> listOf(
                SubjectInfo(
                    id = "uni_cs",
                    name = "Intro to Computer Science",
                    category = EducationLevel.UNIVERSITY,
                    code = "CS101",
                    description = "Data Structures, Algorithms, Python/Java, Software Engineering principles.",
                    iconName = "Code",
                    topics = listOf("Object Oriented Programming", "Data Structures & Trees", "Database SQL Systems", "Software Design Patterns")
                ),
                SubjectInfo(
                    id = "uni_econ",
                    name = "Micro & Macroeconomics",
                    category = EducationLevel.UNIVERSITY,
                    code = "ECON",
                    description = "Supply & Demand, Fiscal policy, Inflation, GDP growth, Market structures.",
                    iconName = "TrendingUp",
                    topics = listOf("Market Equilibrium", "Monopoly vs Competition", "National Income Accounting", "Monetary Policy in Ghana")
                ),
                SubjectInfo(
                    id = "uni_bus",
                    name = "Business Management & Marketing",
                    category = EducationLevel.UNIVERSITY,
                    code = "BUS",
                    description = "Organizational behavior, Accounting, Brand strategy, Entrepreneurship in Africa.",
                    iconName = "BusinessCenter",
                    topics = listOf("Financial Statements Analysis", "Digital Marketing Strategy", "Operations Management", "Venture Capital")
                )
            )
        }
    }

    fun getQuizQuestions(subjectCode: String): List<QuizQuestion> {
        return listOf(
            QuizQuestion(
                id = 1,
                question = "What is the discriminant in the quadratic equation ax² + bx + c = 0?",
                options = listOf("b² - 4ac", "4ac - b²", "-b ± √(b² - 4ac)", "b² + 4ac"),
                correctAnswerIndex = 0,
                explanation = "The discriminant D is defined as b² - 4ac. It determines the nature of the roots."
            ),
            QuizQuestion(
                id = 2,
                question = "Which organelle is known as the powerhouse of the cell in Integrated Science?",
                options = listOf("Nucleus", "Ribosome", "Mitochondrion", "Golgi Apparatus"),
                correctAnswerIndex = 2,
                explanation = "Mitochondria produce ATP energy through cellular respiration."
            ),
            QuizQuestion(
                id = 3,
                question = "In Ghana, what was the year of independence?",
                options = listOf("1948", "1957", "1960", "1966"),
                correctAnswerIndex = 1,
                explanation = "Ghana gained independence on March 6, 1957 under Dr. Kwame Nkrumah."
            ),
            QuizQuestion(
                id = 4,
                question = "In WASSCE English, which part of speech modifies a verb, an adjective, or another adverb?",
                options = listOf("Noun", "Adjective", "Adverb", "Preposition"),
                correctAnswerIndex = 2,
                explanation = "Adverbs modify verbs, adjectives, or other adverbs (e.g. 'runs quickly')."
            ),
            QuizQuestion(
                id = 5,
                question = "What is the SI unit for electric current?",
                options = listOf("Volt (V)", "Ampere (A)", "Ohm (Ω)", "Watt (W)"),
                correctAnswerIndex = 1,
                explanation = "The SI unit for measuring electric current is the Ampere (A)."
            )
        )
    }
}
