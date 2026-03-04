package com.example.blink.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blink.ui.theme.*

data class FlashCard(
    val question: String,
    val answer: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardScreen(
    subjectName: String,
    onBackClick: () -> Unit
) {
    val cards = remember { generateFlashcards(subjectName) }
    var currentIndex by remember { mutableStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    // Animation states
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        finishedListener = {
            // Optional: reset logic if needed
        }
    )

    // Reset flip state when changing cards
    LaunchedEffect(currentIndex) {
        isFlipped = false
    }

    Scaffold(
        containerColor = Zinc950,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = subjectName,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Zinc950)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Progress Indicator
            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / cards.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = Orange500,
                trackColor = Zinc800,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Card Counter
            Text(
                text = "${currentIndex + 1} / ${cards.size}",
                fontFamily = Poppins,
                fontSize = 14.sp,
                color = Zinc500
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Flashcard Container with Swipe Gesture
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            when {
                                dragAmount < -300 && currentIndex < cards.size - 1 -> {
                                    currentIndex++
                                }
                                dragAmount > 300 && currentIndex > 0 -> {
                                    currentIndex--
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // The Flipping Card
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (rotation <= 90f) {
                        FlashcardFace(
                            text = cards[currentIndex].question,
                            label = "Question",
                            backgroundColor = Zinc900,
                            contentColor = Color.White
                        )
                    } else {
                        FlashcardFace(
                            text = cards[currentIndex].answer,
                            label = "Answer",
                            backgroundColor = Orange500,
                            contentColor = Color.White,
                            modifier = Modifier.graphicsLayer { rotationY = 180f }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Control Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Previous",
                        tint = if (currentIndex > 0) Zinc400 else Zinc700,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Button(
                    onClick = { isFlipped = !isFlipped },
                    modifier = Modifier
                        .height(56.dp)
                        .width(120.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Zinc800),
                    elevation = ButtonDefaults.buttonElevation(4.dp)
                ) {
                    Icon(Icons.Filled.Flip, contentDescription = "Flip", modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Flip", fontFamily = Poppins, fontWeight = FontWeight.Bold)
                }

                IconButton(
                    onClick = { if (currentIndex < cards.size - 1) currentIndex++ },
                    enabled = currentIndex < cards.size - 1
                ) {
                    Icon(
                        Icons.Filled.NavigateNext,
                        contentDescription = "Next",
                        tint = if (currentIndex < cards.size - 1) Color.White else Zinc700,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun FlashcardFace(
    text: String,
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label.uppercase(),
                fontFamily = Poppins,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor.copy(alpha = 0.5f),
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = text,
                fontFamily = Poppins,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Helper to generate data for ALL 20 subjects
fun generateFlashcards(subject: String): List<FlashCard> {
    return when (subject) {
        "Mathematics" -> listOf(
            FlashCard("What is the derivative of x²?", "2x"),
            FlashCard("What is the Pythagorean theorem?", "a² + b² = c²"),
            FlashCard("What is the quadratic formula?", "x = (-b ± √(b²-4ac)) / 2a"),
            FlashCard("What is the value of Pi (approx)?", "3.14159"),
            FlashCard("What is an isosceles triangle?", "A triangle with two equal sides."),
            FlashCard("What is the slope of a vertical line?", "Undefined"),
            FlashCard("What is the integral of 1/x?", "ln|x| + C"),
            FlashCard("Define a prime number.", "A number greater than 1 with only two factors: 1 and itself."),
            FlashCard("What is the area of a circle?", "πr²"),
            FlashCard("What is the circumference of a circle?", "2πr"),
            FlashCard("What is a scalene triangle?", "A triangle with all sides of different lengths."),
            FlashCard("What is the derivative of sin(x)?", "cos(x)"),
            FlashCard("What is the derivative of cos(x)?", "-sin(x)"),
            FlashCard("What is the log of 1?", "0"),
            FlashCard("What is 2³?", "8"),
            FlashCard("What is the square root of 144?", "12"),
            FlashCard("What is a polygon with 5 sides called?", "Pentagon"),
            FlashCard("What is the sum of angles in a triangle?", "180 degrees"),
            FlashCard("Define 'factorial'.", "The product of an integer and all the integers below it."),
            FlashCard("What is a rational number?", "A number that can be expressed as a fraction.")
        )
        "English" -> listOf(
            FlashCard("What is a noun?", "A word that represents a person, place, thing, or idea."),
            FlashCard("Define 'Metaphor'.", "A figure of speech comparing two unlike things without using 'like' or 'as'."),
            FlashCard("What is the past tense of 'write'?", "Wrote"),
            FlashCard("What is a synonym for 'happy'?", "Joyful, Elated, Content."),
            FlashCard("Identify the subject: 'The quick brown fox jumps.'", "The fox."),
            FlashCard("What is an adjective?", "A word that describes a noun."),
            FlashCard("What is an adverb?", "A word that modifies a verb, adjective, or other adverb."),
            FlashCard("Define 'Simile'.", "A comparison using 'like' or 'as'."),
            FlashCard("What is the plural of 'child'?", "Children"),
            FlashCard("What is the opposite of 'benevolent'?", "Malevolent"),
            FlashCard("What is a pronoun?", "A word used instead of a noun."),
            FlashCard("Define 'Alliteration'.", "The occurrence of the same letter or sound at the beginning of adjacent words."),
            FlashCard("What is the past participle of 'go'?", "Gone"),
            FlashCard("What is a conjunction?", "A word used to connect clauses or sentences."),
            FlashCard("Give an example of an abstract noun.", "Love, Freedom, Happiness."),
            FlashCard("What is the difference between 'their' and 'there'?", "'Their' is possessive; 'there' refers to a place."),
            FlashCard("Define 'Hyperbole'.", "Exaggerated statements not meant to be taken literally."),
            FlashCard("What is a clause?", "A group of words containing a subject and a predicate."),
            FlashCard("What is a preposition?", "A word governing a noun to express relation (e.g., 'in', 'at')."),
            FlashCard("Define 'Oxymoron'.", "A figure of speech where contradictory terms appear together (e.g., 'deafening silence').")
        )
        "Physics" -> listOf(
            FlashCard("What is Newton's First Law?", "An object in motion stays in motion unless acted upon by a force."),
            FlashCard("Formula for Force?", "F = ma"),
            FlashCard("Unit of electric current?", "Ampere (A)"),
            FlashCard("What is the speed of light?", "Approximately 3 x 10⁸ m/s"),
            FlashCard("Define Velocity.", "Speed with direction."),
            FlashCard("What is the unit of frequency?", "Hertz (Hz)"),
            FlashCard("What is the acceleration due to gravity on Earth?", "Approximately 9.8 m/s²"),
            FlashCard("What is the SI unit of power?", "Watt"),
            FlashCard("Define 'Work' in physics.", "Force applied over a distance (W = Fd)."),
            FlashCard("What is the unit of resistance?", "Ohm (Ω)"),
            FlashCard("What is the focal length of a plane mirror?", "Infinite."),
            FlashCard("State Ohm's Law.", "V = IR"),
            FlashCard("What is the unit of electric potential?", "Volt (V)"),
            FlashCard("Define 'Dispersion'.", "The splitting of white light into its constituent colors."),
            FlashCard("What is the formula for kinetic energy?", "KE = 1/2 mv²"),
            FlashCard("What is refraction?", "The bending of light as it passes from one medium to another."),
            FlashCard("Unit of pressure?", "Pascal (Pa)"),
            FlashCard("Define 'Inertia'.", "The tendency of an object to resist changes in its state of motion."),
            FlashCard("What is the principle of moments?", "For a body in equilibrium, clockwise moments equal anticlockwise moments."),
            FlashCard("What is the formula for wave speed?", "v = fλ (frequency x wavelength)")
        )
        "Chemistry" -> listOf(
            FlashCard("What is the atomic number of Carbon?", "6"),
            FlashCard("Formula for Water?", "H₂O"),
            FlashCard("What is an ion?", "An atom with a net electric charge due to loss or gain of electrons."),
            FlashCard("pH of pure water?", "7"),
            FlashCard("What group are Noble Gases in?", "Group 18"),
            FlashCard("What is the atomic number of Oxygen?", "8"),
            FlashCard("Define 'Isotope'.", "Atoms of the same element with different numbers of neutrons."),
            FlashCard("What is the charge of a proton?", "Positive (+1)"),
            FlashCard("What is an anion?", "A negatively charged ion."),
            FlashCard("Formula for Methane?", "CH₄"),
            FlashCard("What is the periodic trend for atomic radius down a group?", "It increases."),
            FlashCard("What is the chemical symbol for Gold?", "Au"),
            FlashCard("What is the chemical symbol for Silver?", "Ag"),
            FlashCard("Define 'Catalyst'.", "A substance that increases the rate of a reaction without being consumed."),
            FlashCard("What is the molar mass of CO₂?", "44 g/mol"),
            FlashCard("What type of bond involves sharing electrons?", "Covalent bond."),
            FlashCard("What is the lightest element?", "Hydrogen."),
            FlashCard("Define 'Exothermic reaction'.", "A reaction that releases heat."),
            FlashCard("What gas do plants absorb from the atmosphere?", "Carbon Dioxide (CO₂)"),
            FlashCard("What is the formula for Sodium Chloride?", "NaCl")
        )
        "Biology" -> listOf(
            FlashCard("What is the powerhouse of the cell?", "Mitochondria"),
            FlashCard("What is photosynthesis?", "Process plants use to convert light into energy."),
            FlashCard("DNA stands for?", "Deoxyribonucleic Acid"),
            FlashCard("Largest organ in the human body?", "Skin"),
            FlashCard("What is the basic unit of life?", "Cell"),
            FlashCard("What organ system contains the heart?", "Circulatory system"),
            FlashCard("What is the function of the ribosome?", "Protein synthesis."),
            FlashCard("Define 'Heterotroph'.", "An organism that cannot produce its own food."),
            FlashCard("What is the genetic material found in the nucleus?", "DNA"),
            FlashCard("What part of the plant conducts photosynthesis?", "Leaves (specifically chloroplasts)"),
            FlashCard("What is the process of cell division called?", "Mitosis"),
            FlashCard("What gas do animals breathe in?", "Oxygen"),
            FlashCard("Define 'Ecosystem'.", "A community of living organisms interacting with their environment."),
            FlashCard("What is the role of red blood cells?", "To transport oxygen."),
            FlashCard("What is the function of the stomata?", "Gas exchange in leaves."),
            FlashCard("What is the scientific name for humans?", "Homo sapiens"),
            FlashCard("What system controls the body via electrical signals?", "Nervous system"),
            FlashCard("Define 'Autotroph'.", "An organism that can produce its own food (e.g., plants)."),
            FlashCard("What is the green pigment in plants called?", "Chlorophyll"),
            FlashCard("What is the cell wall made of in plants?", "Cellulose")
        )
        "Economics" -> listOf(
            FlashCard("What is Economics?", "The study of how society manages its scarce resources."),
            FlashCard("Define 'Scarcity'.", "The limited nature of society’s resources."),
            FlashCard("What is 'Opportunity Cost'?", "Whatever must be given up to obtain some item."),
            FlashCard("Define 'Demand'.", "The quantity of a good that consumers are willing and able to purchase."),
            FlashCard("Define 'Supply'.", "The quantity of a good that sellers are willing and able to sell."),
            FlashCard("What is 'Equilibrium Price'?", "The price that balances quantity supplied and quantity demanded."),
            FlashCard("What is GDP?", "Gross Domestic Product; the market value of all final goods and services produced within a country."),
            FlashCard("Define 'Inflation'.", "An increase in the overall level of prices in the economy."),
            FlashCard("What is a 'Monopoly'?", "A market structure with a single seller of a good with no close substitutes."),
            FlashCard("What are the Factors of Production?", "Land, Labor, Capital, and Entrepreneur."),
            FlashCard("Define 'Unemployment'.", "The state of being without a job while actively seeking work."),
            FlashCard("What is a 'Tariff'?", "A tax on goods produced abroad and sold domestically."),
            FlashCard("What is 'Budget Deficit'?", "An excess of government spending over government revenue."),
            FlashCard("Define 'Labor Force'.", "The total number of workers, including the employed and unemployed."),
            FlashCard("What is 'Privatization'?", "The process of transferring ownership of a business from the public sector to the private sector."),
            FlashCard("What is 'Division of Labor'?", "The breakdown of production into separate tasks performed by different workers."),
            FlashCard("Define 'Capital'.", "Man-made resources used in the production process."),
            FlashCard("What is a 'Price Floor'?", "A legal minimum on the price at which a good can be sold."),
            FlashCard("Define 'Subsidy'?", "A payment made by the government to support a business or market."),
            FlashCard("What is 'Trade-off'?", "Giving up one benefit in order to gain another.")
        )
        "Geography" -> listOf(
            FlashCard("What is the Equator?", "An imaginary line drawn round the earth midway between the poles."),
            FlashCard("Define 'Latitude'.", "The angular distance of a place north or south of the earth's equator."),
            FlashCard("Define 'Longitude'.", "The angular distance of a place east or west of the Greenwich meridian."),
            FlashCard("What is the Greenwich Meridian?", "The prime meridian (0° longitude), passing through Greenwich, London."),
            FlashCard("What is a 'Plateau'?", "An area of relatively level high ground."),
            FlashCard("Define 'Erosion'.", "The process of eroding or being eroded by wind, water, or other natural agents."),
            FlashCard("What is the 'Water Table'?", "The upper level of an underground surface in which the soil or rocks are permanently saturated with water."),
            FlashCard("What is a 'Delta'?", "A landform created by deposition of sediment that is carried by a river as the flow leaves its mouth."),
            FlashCard("Define 'Climate'.", "The average weather conditions in an area over a long period."),
            FlashCard("What is a 'Biome'?", "A large naturally occurring community of flora and fauna occupying a major habitat."),
            FlashCard("What are the layers of the Earth?", "Crust, Mantle, Outer Core, Inner Core."),
            FlashCard("Define 'Volcano'.", "A rupture in the crust of a planetary-mass object that allows hot lava, volcanic ash, and gases to escape."),
            FlashCard("What is a 'Tsunami'?", "A series of large waves caused by a disruption in the ocean (e.g., earthquake)."),
            FlashCard("Define 'Population Density'.", "The number of people living per unit of area."),
            FlashCard("What is a 'Scale' on a map?", "The relationship between distance on the map and the corresponding distance on the ground."),
            FlashCard("Define 'Urbanization'.", "The process of making an area more urban (cities and towns)."),
            FlashCard("What is a 'Watershed'?", "An area of land that separates waters flowing to different rivers, basins, or seas."),
            FlashCard("Define 'Weathering'.", "The breaking down of rocks, soil, and minerals through direct contact with the atmosphere."),
            FlashCard("What are 'Sedimentary Rocks'?", "Rocks formed from the accumulation of sediment."),
            FlashCard("What is 'Deforestation'?", "The action of clearing a wide area of trees.")
        )
        "Literature" -> listOf(
            FlashCard("Define 'Protagonist'.", "The leading character or one of the major characters in a drama, movie, novel, etc."),
            FlashCard("Define 'Antagonist'.", "A person who actively opposes or is hostile to someone or something; an adversary."),
            FlashCard("What is a 'Metaphor'?", "A figure of speech in which a word or phrase is applied to an object or action to which it is not literally applicable."),
            FlashCard("What is 'Personification'?", "The attribution of a personal nature or human characteristics to something nonhuman."),
            FlashCard("Define 'Plot'.", "The main events of a play, novel, movie, or similar work, devised and presented by the writer as an interrelated sequence."),
            FlashCard("What is 'Setting'?", "The place or type of surroundings where something is positioned or where an event takes place."),
            FlashCard("Define 'Theme'.", "The central topic, subject, or message within a narrative."),
            FlashCard("What is a 'Tragedy'?", "A play dealing with tragic events and having an unhappy ending, especially concerning the downfall of the main character."),
            FlashCard("Define 'Comedy'.", "A play characterized by its humorous or satirical tone and its depiction of amusing people or incidents."),
            FlashCard("What is 'Irony'?", "The expression of one's meaning by using language that normally signifies the opposite, typically for humorous or emphatic effect."),
            FlashCard("Define 'Soliloquy'.", "An act of speaking one's thoughts aloud when by oneself or regardless of any hearers, especially by a character in a play."),
            FlashCard("What is 'Alliteration'?", "The occurrence of the same letter or sound at the beginning of adjacent or closely connected words."),
            FlashCard("Define 'Satire'?", "The use of humor, irony, exaggeration, or ridicule to expose and criticize people's stupidity or vices."),
            FlashCard("What is a 'Prose'?", "Written or spoken language in its ordinary form, without metrical structure."),
            FlashCard("Define 'Poetry'?", "Literary work in which special intensity is given to the expression of feelings and ideas by the use of distinctive style and rhythm."),
            FlashCard("What is a 'Drama'?", "A composition in prose or verse presenting in dialogue or pantomime a story involving conflict or contrast of character."),
            FlashCard("Define 'Flashback'?", "A scene in a movie, novel, etc., set in a time earlier than the main story."),
            FlashCard("Define 'Hyperbole'?", "Exaggerated statements or claims not meant to be taken literally."),
            FlashCard("What is a 'Symbol'?", "A mark, character, or object used as a conventional representation of an object, function, or process."),
            FlashCard("Define 'Climax'?", "The most intense, exciting, or important point of something; a culmination.")
        )
        "Government" -> listOf(
            FlashCard("Define 'Government'.", "The system by which a state or community is governed."),
            FlashCard("What is 'Democracy'?", "A system of government by the whole population or all the eligible members of a state, typically through elected representatives."),
            FlashCard("Define 'Constitution'.", "A body of fundamental principles or established precedents according to which a state or other organization is acknowledged to be governed."),
            FlashCard("What are the Arms of Government?", "Executive, Legislature, and Judiciary."),
            FlashCard("Define 'Sovereignty'.", "The authority of a state to govern itself or another state; supreme power."),
            FlashCard("What is a 'Republic'?", "A state in which supreme power is held by the people and their elected representatives."),
            FlashCard("Define 'Federalism'.", "The division of power between a central government and regional governments."),
            FlashCard("What is a 'Legislature'?", "The legislative body of a country or state."),
            FlashCard("Define 'Executive'?", "The branch of government responsible for putting laws into effect."),
            FlashCard("What is the 'Judiciary'?", "The judicial authorities of a country; judges collectively."),
            FlashCard("Define 'Citizenship'.", "The status of a citizen with rights and duties."),
            FlashCard("What is a 'Pressure Group'?", "A group of people who try to influence government policy but do not seek election."),
            FlashCard("Define 'Public Opinion'.", "The collective opinion of the people of a society on a specific topic or voting intention."),
            FlashCard("What is an 'Election'?", "A formal and organized choice by vote of a person for a political office or other position."),
            FlashCard("Define 'Political Party'?", "An organized group of people with at least roughly similar political aims and opinions."),
            FlashCard("What is 'Rule of Law'?", "The restriction of the arbitrary exercise of power by subordinating it to well-defined and established laws."),
            FlashCard("Define 'Military Coup'?", "A sudden, violent, and illegal seizure of power from a government by the military."),
            FlashCard("What is a 'Unitary System'?", "A system of political organization in which most or all of the governing power resides in a centralized government."),
            FlashCard("Define 'Bye-law'?", "A rule made by a local authority or corporation for the regulation of its affairs."),
            FlashCard("What is 'Impeachment'?", "The action of calling into question the integrity or validity of a public official.")
        )
        "Commerce" -> listOf(
            FlashCard("Define 'Commerce'.", "The activity of buying and selling, especially on a large scale."),
            FlashCard("What is 'Trade'?", "The action of buying and selling goods and services."),
            FlashCard("Differentiate between Home and Foreign Trade.", "Home trade is within the country; Foreign trade is between countries."),
            FlashCard("Who is an 'Entrepreneur'?", "A person who organizes and operates a business or businesses, taking on greater than normal financial risks."),
            FlashCard("Define 'Insurance'?", "A practice or arrangement by which a company or government agency provides a guarantee of compensation for specified loss, damage, illness, or death."),
            FlashCard("What is 'Banking'?", "The business activity of accepting and safeguarding money owned by other individuals and entities."),
            FlashCard("Define 'Transportation'?", "The action of transporting someone or something or the process of being transported."),
            FlashCard("What is a 'Warehouse'?", "A large building where raw materials or manufactured goods may be stored prior to their distribution for sale."),
            FlashCard("Define 'Advertising'?", "The activity or profession of producing advertisements for commercial products or services."),
            FlashCard("What is a 'Partnership'?", "An association of two or more persons who carry on a business for profit as co-owners."),
            FlashCard("Define 'Limited Liability'?", "The status of being legally responsible for a company's debts only to the extent of the nominal value of one's shares in it."),
            FlashCard("What is a 'Joint Venture'?", "A commercial enterprise undertaken jointly by two or more parties that otherwise retain their distinct identities."),
            FlashCard("Define 'Consumer'?", "A person who purchases goods and services for personal use."),
            FlashCard("What is a 'Cheque'?", "A document that orders a bank to pay a specific amount of money from a person's account to the person in whose name the cheque has been issued."),
            FlashCard("Define 'Capital' in commerce.", "Wealth in the form of money or other assets owned by a person or organization."),
            FlashCard("What is a 'Stock Exchange'?", "A market in which securities are bought and sold."),
            FlashCard("Define 'Production'?", "The action of making or manufacturing from components or raw materials."),
            FlashCard("What is 'Wholesaling'?", "The business of selling of goods in large quantities and at low prices, typically to be retailed by others."),
            FlashCard("Define 'Retailing'?", "The sale of goods to the public in relatively small quantities for use or consumption."),
            FlashCard("What is 'E-commerce'?", "Commercial transactions conducted electronically on the internet.")
        )
        "Accounting" -> listOf(
            FlashCard("Define 'Accounting'.", "The process of recording, summarizing, and reporting financial transactions."),
            FlashCard("What is the 'Double Entry Principle'?", "Every transaction affects at least two accounts: one debit and one credit."),
            FlashCard("Define 'Asset'.", "A resource with economic value that an individual, corporation, or country owns or controls."),
            FlashCard("Define 'Liability'.", "A company's financial debts or obligations that arise during the course of its business operations."),
            FlashCard("What is 'Capital'?", "Financial assets or the physical factors of production owned by a business."),
            FlashCard("Define 'Balance Sheet'.", "A statement of the assets, liabilities, and capital of a business at a specific point in time."),
            FlashCard("What is a 'Ledger'?", "A book or collection of accounts in which account transactions are recorded."),
            FlashCard("Define 'Journal'?", "A detailed account that records all the financial transactions of a business."),
            FlashCard("What is 'Depreciation'?", "An accounting method of allocating the cost of a tangible or physical asset over its useful life."),
            FlashCard("Define 'Profit'.", "A financial gain, especially the difference between the amount earned and the amount spent."),
            FlashCard("What is a 'Trial Balance'?", "A list of all the general ledger account titles contained in the ledger of a business."),
            FlashCard("Define 'Credit' (Cr).", "An accounting entry that either decreases assets or increases liabilities and equity."),
            FlashCard("Define 'Debit' (Dr).", "An accounting entry that either increases assets or decreases liabilities and equity."),
            FlashCard("What are 'Current Assets'?", "Assets that are expected to be sold, consumed, or exhausted through the normal business operations within one year."),
            FlashCard("Define 'Fixed Assets'?", "Long-term tangible pieces of property that a firm owns and uses in the production of its income."),
            FlashCard("What is 'Accrual'?", "The accumulation of interest or different investments over time."),
            FlashCard("Define 'Bank Reconciliation'.", "A process that explains the difference between the bank balance shown in an organization's bank statement."),
            FlashCard("What is a 'Fiscal Year'?", "A one-year period that companies and governments use for financial reporting and budgeting."),
            FlashCard("Define 'Invoice'?", "A list of goods sent or services provided, with a statement of the sum due for these."),
            FlashCard("What is 'Bad Debt'?", "A debt that is not collectible and therefore worthless to the creditor.")
        )
        "Civic Ed" -> listOf(
            FlashCard("Define 'Civic Education'.", "The study of the theoretical, political and practical aspects of citizenship."),
            FlashCard("What are 'Values'?", "Principles or standards of behaviour; one's judgment of what is important in life."),
            FlashCard("Define 'Integrity'.", "The quality of being honest and having strong moral principles."),
            FlashCard("Define 'Citizenship'?", "The position or status of being a citizen of a particular country."),
            FlashCard("What are 'Human Rights'?", "Rights inherent to all human beings, regardless of race, sex, nationality, ethnicity, language, religion."),
            FlashCard("Define 'Constitution'?", "A body of fundamental principles or established precedents according to which a state is acknowledged to be governed."),
            FlashCard("What is 'Democracy'?", "A system of government by the whole population or all the eligible members of a state, typically through elected representatives."),
            FlashCard("Define 'Rule of Law'?", "The restriction of the arbitrary exercise of power by subordinating it to well-defined and established laws."),
            FlashCard("What is 'Orderliness'?", "The quality of being well arranged or organized."),
            FlashCard("Define 'Courage'.", "The ability to do something that frightens one."),
            FlashCard("What is 'Discipline'?", "The practice of training people to obey rules or a code of behavior."),
            FlashCard("Define 'Selflessness'?", "Concern more with the needs and wishes of others than with one's own."),
            FlashCard("What is a 'Community'?", "A group of people living in the same place or having a particular characteristic in common."),
            FlashCard("Define 'Responsibility'?", "The state or fact of having a duty to deal with something or of having control over someone."),
            FlashCard("What is 'Voting'?", "A method for a group such as a meeting or an electorate to make a collective decision."),
            FlashCard("Define 'Nationalism'?", "Identification with one's own nation and support for its interests, especially to the exclusion or detriment of the interests of other nations."),
            FlashCard("What are 'Traffic Regulations'?", "Rules or guidelines governing the movement of traffic."),
            FlashCard("Define 'Drug Abuse'?", "The habitual taking of addictive or illegal drugs."),
            FlashCard("What is 'Cultism'?", "A ritual practice by a group of people whose membership, admission, policy and initiation formalities are done in secret."),
            FlashCard("Define 'HIV/AIDS'?", "Human Immunodeficiency Virus / Acquired Immunodeficiency Syndrome.")
        )
        "Computer" -> listOf(
            FlashCard("What is a Computer?", "An electronic device for storing and processing data, typically in binary form, according to instructions given to it in a variable program."),
            FlashCard("Define 'Hardware'.", "The physical parts or components of a computer."),
            FlashCard("Define 'Software'.", "Programs and data that a computer uses."),
            FlashCard("What is an 'Operating System'?", "The software that supports a computer's basic functions, such as scheduling tasks and controlling peripherals."),
            FlashCard("Define 'CPU'.", "Central Processing Unit; the brain of the computer."),
            FlashCard("What is 'RAM'?", "Random Access Memory; a form of computer memory that can be read and changed in any order."),
            FlashCard("Define 'ROM'.", "Read-Only Memory; a type of non-volatile memory used in computers."),
            FlashCard("What is an 'Algorithm'?", "A process or set of rules to be followed in calculations or other problem-solving operations."),
            FlashCard("Define 'Internet'?", "A global computer network providing a variety of information and communication facilities."),
            FlashCard("What is a 'Browser'?", "A program with a graphical user interface for displaying HTML files, used to navigate the World Wide Web."),
            FlashCard("Define 'Database'?", "A structured set of data held in a computer, especially one that is accessible in various ways."),
            FlashCard("What is a 'Virus' in computing?", "A piece of code which is capable of copying itself and typically has a detrimental effect."),
            FlashCard("Define 'Network'?", "A group or system of interconnected people or things."),
            FlashCard("What is 'Wi-Fi'?", "A facility allowing computers, smartphones, or other devices to connect to the internet wirelessly."),
            FlashCard("Define 'Input Device'?", "A peripheral used to provide data and control signals to an information processing system."),
            FlashCard("Define 'Output Device'?", "Any piece of computer hardware equipment which converts information into human-readable form."),
            FlashCard("What is 'Binary'?", "A system of numerical notation that has 2 rather than 10 as a base."),
            FlashCard("Define 'Cloud Computing'?", "The practice of using a network of remote servers hosted on the Internet to store, manage, and process data."),
            FlashCard("What is a 'Pixel'?", "A minute area of illumination on a display screen, one of many from which an image is composed."),
            FlashCard("Define 'Programming Language'?", "A formal language comprising a set of instructions that produce various kinds of output.")
        )
        "Agric Sci" -> listOf(
            FlashCard("Define 'Agriculture'.", "The science or practice of farming, including cultivation of the soil and the rearing of animals."),
            FlashCard("What are 'Crops'?", "A cultivated plant that is grown as food, especially a grain, fruit, or vegetable."),
            FlashCard("Define 'Livestock'?", "Farm animals regarded as an asset."),
            FlashCard("What is 'Photosynthesis'?", "The process by which green plants and some other organisms use sunlight to synthesize foods from carbon dioxide and water."),
            FlashCard("Define 'Irrigation'?", "The supply of water to land or crops to help growth."),
            FlashCard("What is 'Pest'?", "A destructive insect or other animal that attacks crops, food, livestock, etc."),
            FlashCard("Define 'Herbicide'?", "A substance that is toxic to plants, used to destroy unwanted vegetation."),
            FlashCard("What is 'Soil Erosion'?", "The displacement of the upper layer of soil."),
            FlashCard("Define 'Organic Farming'?", "A method of farming that avoids or largely excludes the use of synthetic fertilizers, pesticides, growth regulators, and livestock feed additives."),
            FlashCard("What is 'Fish Farming'?", "The principal form of aquaculture involving the commercial breeding of fish."),
            FlashCard("Define 'Poultry'?", "Domestic fowl, such as chickens, turkeys, ducks, and geese."),
            FlashCard("What is a 'Ruminant'?", "A mammal that chews the cud and has a stomach with four chambers (e.g., cow)."),
            FlashCard("Define 'Monoculture'?", "The cultivation of a single crop in a given area."),
            FlashCard("What is 'Rotation'?", "The action of rotating around an axis or center (e.g., Crop Rotation)."),
            FlashCard("Define 'Fertilizer'?", "A chemical or natural substance added to soil or land to increase its fertility."),
            FlashCard("What is 'Pasture'?", "Land covered with grass and other low plants suitable for grazing animals."),
            FlashCard("Define 'Harvesting'?", "The process of gathering a ripe crop from the fields."),
            FlashCard("What is 'Propagation'?", "The breeding of specimens of a plant or animal by natural processes from the parent stock."),
            FlashCard("Define 'Tillage'?", "The preparation of land for growing crops."),
            FlashCard("What is 'Agro-forestry'?", "A land use management system in which trees or shrubs are grown around or among crops or pastureland.")
        )
        "History" -> listOf(
            FlashCard("What is History?", "The study of past events, particularly in human affairs."),
            FlashCard("Define 'Primary Source'?", "An immediate, first-hand account of a topic, from people who had a direct connection with it."),
            FlashCard("Define 'Secondary Source'?", "A source that was created later by someone who did not experience first-hand or participate in the events."),
            FlashCard("What is 'Pre-colonial'?", "The period before the establishment of colonial rule."),
            FlashCard("Who was the first President of Nigeria?", "Nnamdi Azikiwe."),
            FlashCard("When did Nigeria gain independence?", "October 1, 1960."),
            FlashCard("What was the 'Slave Trade'?", "The procuring, transporting, and selling of human beings as slaves."),
            FlashCard("Define 'Colonialism'?", "The policy or practice of acquiring full or partial political control over another country, occupying it with settlers, and exploiting it economically."),
            FlashCard("What is 'Amalgamation'?", "The action, process, or result of combining or uniting (Nigeria 1914)."),
            FlashCard("Who is a 'Nationalist'?", "A person who advocates political independence for a country."),
            FlashCard("Define 'Coup d'état'?", "A sudden, violent, and illegal seizure of power from a government."),
            FlashCard("What was the 'Berlin Conference'?", "A meeting where European powers discussed and agreed upon the partitioning of Africa (1884-1885)."),
            FlashCard("Who was Sir Frederick Lugard?", "A British colonial administrator who amalgamated Northern and Southern Nigeria."),
            FlashCard("Define 'Indirect Rule'?", "A system of government used by the British in colonies where local traditional rulers were used to administer the people."),
            FlashCard("What is 'Nationalism'?", "Political, social, and economic ideology and movement characterized by the promotion of the interests of a particular nation."),
            FlashCard("Who was Queen Amina of Zaria?", "A warrior queen of the city-state Zazzau (Zaria) in the 16th century."),
            FlashCard("Define 'Democracy' in historical context.", "A system of government by the whole population, typically through elected representatives."),
            FlashCard("What is the 'Cold War'?", "A state of political hostility between countries characterized by threats, propaganda, and other measures short of open warfare (USA vs USSR)."),
            FlashCard("Define 'Globe' in history context.", "The world or a model of the earth."),
            FlashCard("What is a 'Timeline'?", "A graphic representation of the passage of time as a line.")
        )
        "CRS" -> listOf(
            FlashCard("Who created the heavens and the earth?", "God."),
            FlashCard("What is the first book of the Bible?", "Genesis."),
            FlashCard("Who built the Ark?", "Noah."),
            FlashCard("Who was the father of faith?", "Abraham."),
            FlashCard("Which prophet led the Israelites out of Egypt?", "Moses."),
            FlashCard("What are the Ten Commandments?", "Laws given by God to Moses on Mount Sinai."),
            FlashCard("Who killed Goliath?", "David."),
            FlashCard("Who was the wisest king in the Bible?", "Solomon."),
            FlashCard("What is the New Testament about?", "The life and teachings of Jesus Christ."),
            FlashCard("Who was the mother of Jesus?", "Mary."),
            FlashCard("Who baptized Jesus?", "John the Baptist."),
            FlashCard("How many disciples did Jesus have?", "Twelve."),
            FlashCard("What is the Golden Rule?", "Do unto others as you would have them do unto you."),
            FlashCard("Define 'Salvation'.", "Deliverance from sin and its consequences, believed by Christians to be brought about by faith in Christ."),
            FlashCard("What is 'Grace'?", "The free and unmerited favor of God."),
            FlashCard("What happened on the third day after Jesus died?", "He rose from the dead (Resurrection)."),
            FlashCard("Who denied Jesus three times?", "Peter."),
            FlashCard("What is the Holy Communion?", "A Christian sacrament commemorating the Last Supper."),
            FlashCard("What is a 'Parable'?", "A simple story used to illustrate a moral or spiritual lesson."),
            FlashCard("Define 'Faith'?", "Complete trust or confidence in someone or something; strong belief in God.")
        )
        "IRS" -> listOf(
            FlashCard("What is Islam?", "A monotheistic religion founded by Prophet Muhammad."),
            FlashCard("Who is the last Prophet in Islam?", "Prophet Muhammad (SAW)."),
            FlashCard("What is the Holy Book of Islam?", "The Quran."),
            FlashCard("What are the Five Pillars of Islam?", "Shahadah, Salat, Zakat, Sawm, Hajj."),
            FlashCard("Define 'Shahadah'.", "The declaration of faith."),
            FlashCard("What is 'Salat'?", "The practice of formal prayer."),
            FlashCard("Define 'Zakat'?", "The practice of charitable giving/almsgiving."),
            FlashCard("What is 'Sawm'?", "Fasting during the month of Ramadan."),
            FlashCard("Define 'Hajj'?", "The pilgrimage to Mecca."),
            FlashCard("Who is 'Allah'?", "The Arabic word for God."),
            FlashCard("What is the 'Hadith'?", "The collected traditions of the Prophet Muhammad."),
            FlashCard("Who was the first Caliph?", "Abu Bakr."),
            FlashCard("What is 'Eid-ul-Fitr'?", "The festival marking the end of Ramadan."),
            FlashCard("What is 'Eid-ul-Adha'?", "The festival of sacrifice."),
            FlashCard("Define 'Iman'?", "Faith or belief."),
            FlashCard("What is 'Ihsan'?", "Excellence or perfection in worship."),
            FlashCard("Who is an 'Imam'?", "A leader of prayer in a mosque."),
            FlashCard("What is the 'Sunnah'?", "The way of life prescribed as normative for Muslims on the basis of the teachings and practices of Muhammad."),
            FlashCard("Define 'Jihad'?", "Struggle or striving in the way of God (often interpreted as inner spiritual struggle)."),
            FlashCard("What is the 'Ka'aba'?", "The sacred building in Mecca towards which Muslims face in prayer.")
        )
        "French" -> listOf(
            FlashCard("How do you say 'Hello' in French?", "Bonjour."),
            FlashCard("What is 'Merci'?", "Thank you."),
            FlashCard("How do you say 'Goodbye'?", "Au revoir."),
            FlashCard("What does 'Je m'appelle...' mean?", "My name is..."),
            FlashCard("Translate 'I am fine' to French.", "Je vais bien."),
            FlashCard("What is the French word for 'Water'?", "Eau."),
            FlashCard("How do you say 'Friend' (male)?", "Ami."),
            FlashCard("What are the definite articles in French?", "Le, La, Les."),
            FlashCard("What is the verb 'Être'?", "To be."),
            FlashCard("What is the verb 'Avoir'?", "To have."),
            FlashCard("Translate 'Good morning'", "Bon matin (orBonjour)."),
            FlashCard("What is 'Good night'?", "Bonne nuit."),
            FlashCard("How do you say 'Please'?", "S'il vous plaît."),
            FlashCard("What is 'Oui'?", "Yes."),
            FlashCard("What is 'Non'?", "No."),
            FlashCard("Translate 'How are you?'", "Comment ça va?"),
            FlashCard("What is the French word for 'Book'?", "Livre."),
            FlashCard("How do you count 1 to 3?", "Un, Deux, Trois."),
            FlashCard("What color is 'Rouge'?", "Red."),
            FlashCard("Translate 'School'.", "École.")
        )
        "Further Math" -> listOf(
            FlashCard("Define a 'Matrix'?", "A rectangular array of numbers or symbols arranged in rows and columns."),
            FlashCard("What is a 'Quadratic Equation'?", "An equation of the second degree, meaning it contains at least one term that is squared."),
            FlashCard("Define 'Differentiation'?", "A process of finding a function that outputs the rate of change of one variable with respect to another variable."),
            FlashCard("What is 'Integration'?", "The calculation of an integral, often used to find areas and volumes."),
            FlashCard("Define 'Complex Number'.", "A number of the form a + bi, where a and b are real numbers and i is the imaginary unit."),
            FlashCard("What is a 'Polynomial'?", "An expression of more than two algebraic terms, especially the sum of several terms that contain different powers of the same variable(s)."),
            FlashCard("Define 'Permutation'?", "An arrangement of all or part of a set of objects, with regard to the order of the arrangement."),
            FlashCard("Define 'Combination'?", "A selection of all or part of a set of objects, without regard to the order in which objects are selected."),
            FlashCard("What is 'Binomial Theorem'?", "A formula for expanding expressions that are raised to large powers."),
            FlashCard("Define 'Vector'?", "A quantity having direction as well as magnitude."),
            FlashCard("What is a 'Scalar'?", "A quantity having only magnitude, not direction."),
            FlashCard("Define 'Determinant'?", "A scalar value that is a function of the entries of a square matrix."),
            FlashCard("What is an 'Identity Matrix'?", "A square matrix in which all the elements of the principal diagonal are ones and all other elements are zeros."),
            FlashCard("Define 'Inverse of a Matrix'?", "A matrix that results in an identity matrix when multiplied by the original matrix."),
            FlashCard("What is 'Standard Deviation'?", "A measure of the amount of variation or dispersion of a set of values."),
            FlashCard("Define 'Variance'?", "The expectation of the squared deviation of a random variable from its mean."),
            FlashCard("What is a 'Sequence'?", "An ordered list of numbers."),
            FlashCard("Define 'Series'?", "The sum of the terms of a sequence."),
            FlashCard("What is 'Limit'?", "The value that a function or sequence 'approaches' as the input or index approaches some value."),
            FlashCard("Define 'Radian'?", "A unit of angle measurement, where one radian is the angle subtended at the center of a circle by an arc equal in length to the radius.")
        )
        "Yoruba" -> listOf(
            FlashCard("Ki ni oruko eyan ni ede Yoruba?", "Oruko eniyan."),
            FlashCard("Kini itumo 'Bawo ni'?", "How are you?"),
            FlashCard("Se 'Ekaaro' itumo kini?", "Good morning."),
            FlashCard("Kini itumo 'Ekaasan'?", "Good afternoon."),
            FlashCard("Se 'Ekale' itumo kini?", "Good evening."),
            FlashCard("Kini 'Odu Ifa'?", "A system of divination and literary corpus associated with Ifa."),
            FlashCard("Ta ni 'Baba'?", "Father."),
            FlashCard("Ta ni 'Iya'?", "Mother."),
            FlashCard("Kini itumo 'Omode'?", "Child."),
            FlashCard("Se 'Ara' itumo kini?", "Body."),
            FlashCard("Kini 'Owe'?", "Proverb."),
            FlashCard("Itumo 'Kinihun' kini?", "Lion."),
            FlashCard("Kini 'Ile'?", "House/Home."),
            FlashCard("Se 'Omi' itumo kini?", "Water."),
            FlashCard("Kini 'Ounje'?", "Food."),
            FlashCard("Itumo 'Eja' kini?", "Fish."),
            FlashCard("Kini 'Ise'?", "Work/Job."),
            FlashCard("Se 'Owo' itumo kini?", "Money or Hand."),
            FlashCard("Kini 'Joba'?", "To become king."),
            FlashCard("Itumo 'Ayo' kini?", "Joy.")
        )
        else -> (1..20).map { i ->
            FlashCard("Question $i for $subject?", "Answer $i")
        }
    }
}