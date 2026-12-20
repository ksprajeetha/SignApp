package com.example.data

import com.example.R
import com.example.model.MotionCue
import com.example.model.SignLesson
import com.example.model.SignStep
import com.example.model.VocabPack

object SignCatalog {

    val packs: List<VocabPack> = listOf(
        VocabPack(
            id = "school",
            title = "School",
            hindiLabel = "स्कूल · Vidyalaya",
            subtitle = "Classroom requests, friends, study words, and break-time chat.",
            audienceTag = "Classmates & Teachers",
            imageRes = R.drawable.img_pack_school,
            accentHex = 0xFF0F5E63,
            estimatedMinutes = 8
        ),
        VocabPack(
            id = "family",
            title = "Family",
            hindiLabel = "परिवार · Parivar",
            subtitle = "Warm everyday signs for parents, siblings, grandparents, and home.",
            audienceTag = "Parents & Siblings",
            imageRes = R.drawable.img_pack_family,
            accentHex = 0xFFE07A2F,
            estimatedMinutes = 7
        ),
        VocabPack(
            id = "food",
            title = "Food",
            hindiLabel = "भोजन · Bhojan",
            subtitle = "Mealtime staples from water and roti to lunchbox favorites.",
            audienceTag = "Home & Tiffin",
            imageRes = R.drawable.img_pack_food,
            accentHex = 0xFF4B7B5C,
            estimatedMinutes = 7
        ),
        VocabPack(
            id = "greetings",
            title = "Greetings",
            hindiLabel = "अभिवादन · Abhivadan",
            subtitle = "Welcoming hellos, polite words, and expressive feelings to connect fast.",
            audienceTag = "First Conversations",
            imageRes = null,
            accentHex = 0xFF7D5333,
            estimatedMinutes = 6
        )
    )

    val lessons: List<SignLesson> = listOf(
        // --- SCHOOL PACK ---
        SignLesson(
            id = "school_teacher",
            packId = "school",
            title = "Teacher",
            hindiWord = "शिक्षक (Shikshak)",
            phoneticHint = "Open hand near temple, moving gently forward",
            durationSec = 18,
            difficulty = "Beginner",
            handshape = "Flat hand or pinched fingers ('O' shape)",
            placement = "Side of the forehead / temple",
            movement = "Bring fingertips forward twice, like sharing knowledge",
            facialCue = "Attentive, respectful expression with a light nod",
            exampleSentence = "Look, the Teacher is starting our story time!",
            parentTip = "Teachers can sign 'LOOK' before speaking and keep their face well-lit so deaf students can read expressions comfortably.",
            steps = listOf(
                SignStep("Setup", "Lift your dominant hand lightly near your forehead temple.", "0:00 – 0:06", MotionCue.TAP_FOREHEAD),
                SignStep("Action", "Draw fingertips gently forward twice to show sharing ideas.", "0:06 – 0:12", MotionCue.POINT_UP),
                SignStep("Expression", "Hold eye contact with a warm, respectful nod.", "0:12 – 0:18", MotionCue.THUMBS_UP)
            ),
            cameraRubric = "One hand raised cleanly near the forehead/temple region with fingers gathered or flat moving slightly forward; respectful neutral-to-warm expression."
        ),
        SignLesson(
            id = "school_book",
            packId = "school",
            title = "Book",
            hindiWord = "किताब (Kitab)",
            phoneticHint = "Palms together, opening outward like pages",
            durationSec = 14,
            difficulty = "Beginner",
            handshape = "Both flat palms pressed together",
            placement = "Chest level, comfortably visible",
            movement = "Keep pinky edges touching and hinge open like a book cover",
            facialCue = "Relaxed, engaged expression looking at your partner",
            exampleSentence = "Let's open our science Book together.",
            parentTip = "Hold your hands slightly below chin level so your facial cues remain unobstructed while signing.",
            steps = listOf(
                SignStep("Setup", "Press both flat palms together in front of your chest.", "0:00 – 0:05", MotionCue.PRAYER_PALMS),
                SignStep("Open", "Keep pinky edges touching and open palms outward.", "0:05 – 0:10", MotionCue.TWO_HAND_OPEN),
                SignStep("Hold", "Pause with palms facing up like reading pages.", "0:10 – 0:14", MotionCue.TWO_HAND_OPEN)
            ),
            cameraRubric = "Both flat hands held in front of chest, either pressed together or hinged open palms-up like an open book."
        ),
        SignLesson(
            id = "school_friend",
            packId = "school",
            title = "Friend",
            hindiWord = "दोस्त (Dost)",
            phoneticHint = "Hook both index fingers together gently",
            durationSec = 15,
            difficulty = "Beginner",
            handshape = "Curved index fingers (hook shape)",
            placement = "Mid-chest height in front of you",
            movement = "Link one hooked index finger with the other, then swap sides",
            facialCue = "Warm, genuine smile",
            exampleSentence = "Will you sit next to me, Friend?",
            parentTip = "Classmates love practicing 'FRIEND' on day one—pairing a big smile makes the sign feel instantly welcoming.",
            steps = listOf(
                SignStep("Shape", "Curve both index fingers into soft hooks.", "0:00 – 0:05", MotionCue.POINT_UP),
                SignStep("Link", "Hook the fingers together at chest height.", "0:05 – 0:10", MotionCue.CROSS_ARMS),
                SignStep("Smile", "Switch the top hook once and share a warm smile.", "0:10 – 0:15", MotionCue.THUMBS_UP)
            ),
            cameraRubric = "Two hands meeting near chest center with index fingers hooked/linked together and a friendly smile."
        ),
        SignLesson(
            id = "school_help",
            packId = "school",
            title = "Help",
            hindiWord = "मदद (Madad)",
            phoneticHint = "Closed fist lifting gently from opposite palm",
            durationSec = 16,
            difficulty = "Beginner",
            handshape = "One flat base palm + one closed fist with thumb up",
            placement = "Center of torso, moving slightly upward",
            movement = "Rest the fist on your flat palm and lift both upward together",
            facialCue = "Raised brows when asking 'Can I help?' or gentle smile when offering",
            exampleSentence = "Do you need Help with this maths problem?",
            parentTip = "Moving the sign toward the other person means 'I help you', while pulling it toward yourself means 'Please help me'.",
            steps = listOf(
                SignStep("Base", "Hold your non-dominant hand flat, palm facing upward.", "0:00 – 0:05", MotionCue.TWO_HAND_OPEN),
                SignStep("Support", "Place your dominant fist (thumb up) resting on the palm.", "0:05 – 0:11", MotionCue.THUMBS_UP),
                SignStep("Lift", "Raise both hands upward together smoothly.", "0:11 – 0:16", MotionCue.RAISE_HAND)
            ),
            cameraRubric = "Flat supporting palm underneath a thumbs-up closed fist, lifted near chest height."
        ),
        SignLesson(
            id = "school_pencil",
            packId = "school",
            title = "Write / Pencil",
            hindiWord = "लिखना (Likhna)",
            phoneticHint = "Pinch fingers and draw lines across your palm",
            durationSec = 14,
            difficulty = "Beginner",
            handshape = "Dominant thumb & index pinched like holding a pencil",
            placement = "Non-dominant flat palm facing up",
            movement = "Glide the pinched fingertips sideways like writing on a notebook",
            facialCue = "Focused, relaxed expression",
            exampleSentence = "Please Write your name on the top line.",
            parentTip = "Encourage slow, deliberate strokes across the palm—clear placement helps younger children recognize the word fast.",
            steps = listOf(
                SignStep("Paper", "Hold one flat palm open like a notebook page.", "0:00 – 0:05", MotionCue.TWO_HAND_OPEN),
                SignStep("Pinch", "Pinch thumb and index on your other hand like a pencil.", "0:05 – 0:10", MotionCue.WRITE_PALM),
                SignStep("Write", "Draw a wavy line across the open palm.", "0:10 – 0:14", MotionCue.WRITE_PALM)
            ),
            cameraRubric = "One flat palm held open like paper while the opposite hand mimics holding a pencil writing across the palm."
        ),
        SignLesson(
            id = "school_question",
            packId = "school",
            title = "Question",
            hindiWord = "सवाल (Sawal)",
            phoneticHint = "Trace a gentle question mark in the air",
            durationSec = 16,
            difficulty = "Intermediate",
            handshape = "Extended index finger",
            placement = "Shoulder height, slightly forward",
            movement = "Curve an arc like a '?' then finish with a small dot tap",
            facialCue = "Eyebrows slightly raised or furrowed to show curiosity",
            exampleSentence = "I have a Question about homework.",
            parentTip = "In Indian Sign Language, your eyebrows carry grammar! Gently raising or furrowing them signals that you are asking a question.",
            steps = listOf(
                SignStep("Raise", "Extend your index finger near shoulder level.", "0:00 – 0:05", MotionCue.RAISE_HAND),
                SignStep("Curve", "Trace a clear question mark curve in the air.", "0:05 – 0:11", MotionCue.POINT_UP),
                SignStep("Brows", "Add a tiny dot tap and expressive questioning eyebrows.", "0:11 – 0:16", MotionCue.TAP_FOREHEAD)
            ),
            cameraRubric = "Index finger clearly extended upward in front of shoulder/face space, with an inquisitive facial expression and raised or furrowed eyebrows."
        ),

        // --- FAMILY PACK ---
        SignLesson(
            id = "family_mother",
            packId = "family",
            title = "Mother",
            hindiWord = "माँ (Maa)",
            phoneticHint = "Open hand / thumb gently touching side of chin or cheek",
            durationSec = 15,
            difficulty = "Beginner",
            handshape = "Open hand or gentle bent fingers",
            placement = "Lower chin / side of cheek",
            movement = "Lightly tap chin or side of face near nose ring / bindi cue",
            facialCue = "Warm, affectionate expression",
            exampleSentence = "Mother is waiting at the school gate.",
            parentTip = "ISL has rich regional touches—ask your child's school or Deaf community which local variant of 'Maa' feels most natural at home.",
            steps = listOf(
                SignStep("Lift", "Bring your open hand comfortably near your face.", "0:00 – 0:05", MotionCue.TAP_CHIN),
                SignStep("Tap", "Gently tap the chin or side of cheek twice.", "0:05 – 0:10", MotionCue.TAP_CHEEK),
                SignStep("Warmth", "Pair with a loving, calm smile.", "0:10 – 0:15", MotionCue.HEART_TOUCH)
            ),
            cameraRubric = "Dominant hand lifted gently to touch or tap near the chin or side of cheek/nose with a warm, affectionate expression."
        ),
        SignLesson(
            id = "family_father",
            packId = "family",
            title = "Father",
            hindiWord = "पिता / पापा (Pita)",
            phoneticHint = "Gentle finger cue above upper lip (moustache) or forehead",
            durationSec = 15,
            difficulty = "Beginner",
            handshape = "Index & thumb lightly pinched or open palm",
            placement = "Upper lip / moustache line or forehead",
            movement = "Sweep outward lightly from center above upper lip",
            facialCue = "Warm, steady eye contact",
            exampleSentence = "Father cooked dal and rice for dinner!",
            parentTip = "Practice 'Mother' and 'Father' side by side—contrasting facial placement helps new learners lock both signs in memory quickly.",
            steps = listOf(
                SignStep("Position", "Raise your hand gently above your upper lip.", "0:00 – 0:05", MotionCue.TAP_CHEEK),
                SignStep("Trace", "Glide index and thumb smoothly outward twice.", "0:05 – 0:10", MotionCue.TAP_FOREHEAD),
                SignStep("Finish", "Lower softly while keeping eye contact.", "0:10 – 0:15", MotionCue.THUMBS_UP)
            ),
            cameraRubric = "Dominant hand positioned cleanly near the upper lip/cheek or forehead area in a respectful gentle stroke gesture."
        ),
        SignLesson(
            id = "family_brother",
            packId = "family",
            title = "Brother",
            hindiWord = "भाई (Bhai)",
            phoneticHint = "Moustache/brow cue transitioning to equal index fingers",
            durationSec = 18,
            difficulty = "Intermediate",
            handshape = "Open hand then two parallel index fingers",
            placement = "Upper face level down to chest level",
            movement = "Touch upper lip/brow cue once, then tap both index fingers side-by-side",
            facialCue = "Friendly, upbeat expression",
            exampleSentence = "My Brother wants to play cricket after school.",
            parentTip = "Placing both index fingers side by side means 'same / sibling'—a super helpful building block across Indian Sign Language.",
            steps = listOf(
                SignStep("Cue", "Start with the male cue near upper lip or brow.", "0:00 – 0:06", MotionCue.TAP_FOREHEAD),
                SignStep("Sibling", "Bring both index fingers horizontally side by side.", "0:06 – 0:12", MotionCue.POINT_UP),
                SignStep("Hold", "Tap the parallel fingers lightly together once.", "0:12 – 0:18", MotionCue.CROSS_ARMS)
            ),
            cameraRubric = "Either the upper-face cue or two parallel index fingers touching side-by-side at chest height representing sibling equality."
        ),
        SignLesson(
            id = "family_sister",
            packId = "family",
            title = "Sister",
            hindiWord = "बहन (Behen)",
            phoneticHint = "Cheek/chin cue transitioning to side-by-side index fingers",
            durationSec = 18,
            difficulty = "Intermediate",
            handshape = "Pinched thumb/index then two parallel index fingers",
            placement = "Side of nose/cheek down to chest center",
            movement = "Touch side of face lightly, then align both index fingers together",
            facialCue = "Cheerful, warm smile",
            exampleSentence = "My Sister helped pack your tiffin box.",
            parentTip = "Keep movements crisp and relaxed—siblings often pick up compound signs faster when learning together as a mini game.",
            steps = listOf(
                SignStep("Cue", "Lightly tap the side of your cheek or chin.", "0:00 – 0:06", MotionCue.TAP_CHEEK),
                SignStep("Align", "Move both hands down to chest height.", "0:06 – 0:12", MotionCue.TWO_HAND_OPEN),
                SignStep("Sibling", "Touch index fingers softly side by side.", "0:12 – 0:18", MotionCue.POINT_UP)
            ),
            cameraRubric = "Hand touching cheek/chin area or both index fingers aligned side-by-side horizontally at chest height."
        ),
        SignLesson(
            id = "family_home",
            packId = "family",
            title = "Home",
            hindiWord = "घर (Ghar)",
            phoneticHint = "Fingertips meet overhead like a cozy sloping roof",
            durationSec = 14,
            difficulty = "Beginner",
            handshape = "Both flat palms angled inward",
            placement = "Front of chest up to chin level",
            movement = "Touch fingertips together forming a triangle roof, then drop straight down for walls",
            facialCue = "Calm, cozy expression",
            exampleSentence = "We are going Home after music class.",
            parentTip = "This iconic roof-and-walls shape is easy for toddlers and classmates to remember right away.",
            steps = listOf(
                SignStep("Roof", "Touch fingertips together forming a peaked roof shape.", "0:00 – 0:05", MotionCue.PRAYER_PALMS),
                SignStep("Walls", "Slide palms straight down briefly like side walls.", "0:05 – 0:10", MotionCue.TWO_HAND_OPEN),
                SignStep("Rest", "Pause calmly at chest level.", "0:10 – 0:14", MotionCue.HEART_TOUCH)
            ),
            cameraRubric = "Both flat hands angled together forming a peaked triangle roof in front of upper chest/chin level, or lowering straight as walls."
        ),
        SignLesson(
            id = "family_love",
            packId = "family",
            title = "Love You",
            hindiWord = "प्यार (Pyaar)",
            phoneticHint = "Cross arms softly over chest or place warm hand on heart",
            durationSec = 14,
            difficulty = "Beginner",
            handshape = "Flat open palms over chest",
            placement = "Center of heart / upper chest",
            movement = "Cross forearms softly over chest in a gentle hug motion",
            facialCue = "Tender, genuine smile",
            exampleSentence = "I Love You—have a wonderful day at school!",
            parentTip = "Bedtime and morning drop-offs are magical moments to repeat 'I LOVE YOU' in sign so communication feels natural and joyful.",
            steps = listOf(
                SignStep("Lift", "Raise both open hands gently toward your chest.", "0:00 – 0:05", MotionCue.HEART_TOUCH),
                SignStep("Hug", "Cross arms softly across your heart like a warm hug.", "0:05 – 0:10", MotionCue.CROSS_ARMS),
                SignStep("Smile", "Hold for a beat with bright eye contact.", "0:10 – 0:14", MotionCue.HEART_TOUCH)
            ),
            cameraRubric = "Both hands/arms gently crossed over the chest in a hug gesture, or warm hand pressed directly over heart with a caring smile."
        ),

        // --- FOOD PACK ---
        SignLesson(
            id = "food_water",
            packId = "food",
            title = "Water",
            hindiWord = "पानी (Paani)",
            phoneticHint = "Cupped hand or thumb-up tipping gently toward mouth",
            durationSec = 14,
            difficulty = "Beginner",
            handshape = "Curved 'C' cup shape or thumb pointing to mouth",
            placement = "Just in front of the mouth / chin",
            movement = "Tilt gently toward your lips twice as if taking a sip",
            facialCue = "Raised brows when asking 'Want water?'",
            exampleSentence = "Please pass the Water bottle.",
            parentTip = "Water is one of the highest-impact daily signs for both home and playground safety—teach it to the whole classroom!",
            steps = listOf(
                SignStep("Shape", "Curve your hand softly like holding a small glass.", "0:00 – 0:05", MotionCue.BRING_TO_MOUTH),
                SignStep("Sip", "Tilt your hand gently toward your mouth twice.", "0:05 – 0:10", MotionCue.BRING_TO_MOUTH),
                SignStep("Check", "Raise eyebrows slightly if offering water.", "0:10 – 0:14", MotionCue.THUMBS_UP)
            ),
            cameraRubric = "Hand curved like holding a cup or thumb angled near mouth/chin area, tilted as if sipping water."
        ),
        SignLesson(
            id = "food_eat",
            packId = "food",
            title = "Food / Eat",
            hindiWord = "खाना (Khana)",
            phoneticHint = "Gather fingertips together and tap near lips twice",
            durationSec = 13,
            difficulty = "Beginner",
            handshape = "All five fingertips gently bunched together",
            placement = "In front of your mouth",
            movement = "Tap fingertips lightly toward your lips twice",
            facialCue = "Pleasant expression; nod slightly to offer",
            exampleSentence = "Lunchtime! Are you ready to Eat?",
            parentTip = "Keep the motion soft and natural—like sharing a bite of roti or rice with family.",
            steps = listOf(
                SignStep("Gather", "Bring all five fingertips together in a soft pinch.", "0:00 – 0:05", MotionCue.BRING_TO_MOUTH),
                SignStep("Tap", "Move fingertips gently toward your mouth twice.", "0:05 – 0:09", MotionCue.TAP_CHIN),
                SignStep("Smile", "Keep eyes engaged and relaxed.", "0:09 – 0:13", MotionCue.THUMBS_UP)
            ),
            cameraRubric = "All five fingertips bunched together held right near the lips/mouth in an eating gesture."
        ),
        SignLesson(
            id = "food_roti",
            packId = "food",
            title = "Roti / Chapati",
            hindiWord = "रोटी (Roti)",
            phoneticHint = "Pat both flat palms alternately like shaping warm dough",
            durationSec = 15,
            difficulty = "Beginner",
            handshape = "Open flat palms facing one another",
            placement = "Chest level",
            movement = "Clap/pat palms together lightly while tilting wrists back and forth like patting a roti",
            facialCue = "Cheerful, warm expression",
            exampleSentence = "Would you like two hot Rotis with dal?",
            parentTip = "Food signs based on everyday Indian kitchen motions make dinner table conversations come alive for everyone!",
            steps = listOf(
                SignStep("Hands", "Face both flat palms lightly toward each other.", "0:00 – 0:05", MotionCue.TWO_HAND_OPEN),
                SignStep("Pat", "Gently pat palms alternately like rounding a roti.", "0:05 – 0:10", MotionCue.PRAYER_PALMS),
                SignStep("Finish", "Stop with a friendly nod.", "0:10 – 0:15", MotionCue.THUMBS_UP)
            ),
            cameraRubric = "Two flat open palms facing each other near chest level as if gently patting dough into a round roti."
        ),
        SignLesson(
            id = "food_milk",
            packId = "food",
            title = "Milk",
            hindiWord = "दूध (Doodh)",
            phoneticHint = "Gently squeeze and release a soft fist twice at chest height",
            durationSec = 14,
            difficulty = "Beginner",
            handshape = "Soft open hand squeezing into a loose fist",
            placement = "Mid-chest height, slightly forward",
            movement = "Open and squeeze fingers rhythmically twice",
            facialCue = "Relaxed, welcoming expression",
            exampleSentence = "Here is a warm glass of Milk.",
            parentTip = "Avoid tensing your wrist—soft, fluid squeezes read clearly even from across the kitchen.",
            steps = listOf(
                SignStep("Raise", "Hold your dominant hand at mid-chest level.", "0:00 – 0:05", MotionCue.RAISE_HAND),
                SignStep("Squeeze", "Close fingers softly into a fist and open twice.", "0:05 – 0:10", MotionCue.THUMBS_UP),
                SignStep("Pause", "Finish with a calm smile.", "0:10 – 0:14", MotionCue.TWO_HAND_OPEN)
            ),
            cameraRubric = "One hand held comfortably at chest height in a soft squeezing fist or open-close milking motion."
        ),
        SignLesson(
            id = "food_rice",
            packId = "food",
            title = "Rice",
            hindiWord = "चावल (Chawal)",
            phoneticHint = "Cupped palm paired with gentle spoon-scooping motion",
            durationSec = 16,
            difficulty = "Intermediate",
            handshape = "Cupped non-dominant palm + gathered dominant fingertips",
            placement = "Chest moving slightly toward mouth",
            movement = "Scoop lightly from cupped palm toward mouth once or twice",
            facialCue = "Friendly, casual expression",
            exampleSentence = "We packed lemon Rice in your tiffin today.",
            parentTip = "When signing two-part meal phrases ('Dal + Rice'), pause briefly between words so children can follow easily.",
            steps = listOf(
                SignStep("Bowl", "Curve your non-dominant palm softly like a small bowl.", "0:00 – 0:05", MotionCue.TWO_HAND_OPEN),
                SignStep("Scoop", "Scoop gently using dominant fingers from the palm.", "0:05 – 0:11", MotionCue.WRITE_PALM),
                SignStep("Lift", "Bring fingertips toward mouth with a smile.", "0:11 – 0:16", MotionCue.BRING_TO_MOUTH)
            ),
            cameraRubric = "One cupped palm acting like a bowl while the other hand scoops upward toward the mouth."
        ),
        SignLesson(
            id = "food_fruit",
            packId = "food",
            title = "Fruit",
            hindiWord = "फल (Phal)",
            phoneticHint = "Twist gathered fingertips gently near cheek",
            durationSec = 14,
            difficulty = "Beginner",
            handshape = "Pinched fingertips touching lightly",
            placement = "Side of cheek",
            movement = "Rest lightly on cheek and twist wrist gently outward",
            facialCue = "Bright, smiling expression",
            exampleSentence = "Let's share a fresh Fruit snack during break.",
            parentTip = "Pairing real objects at snack time with their sign helps hearing siblings learn naturally through play.",
            steps = listOf(
                SignStep("Lift", "Bring pinched fingertips up beside your cheek.", "0:00 – 0:05", MotionCue.TAP_CHEEK),
                SignStep("Twist", "Give a gentle outward quarter-twist.", "0:05 – 0:10", MotionCue.CIRCULAR_CHEST),
                SignStep("Smile", "Keep eye contact bright and cheerful.", "0:10 – 0:14", MotionCue.THUMBS_UP)
            ),
            cameraRubric = "Gathered fingertips positioned cleanly near the side of cheek with a pleasant smiling expression."
        ),

        // --- GREETINGS PACK ---
        SignLesson(
            id = "greet_namaste",
            packId = "greetings",
            title = "Namaste / Hello",
            hindiWord = "नमस्ते (Namaste)",
            phoneticHint = "Palms pressed together at chest with a warm slight bow",
            durationSec = 12,
            difficulty = "Beginner",
            handshape = "Both flat palms pressed gently together",
            placement = "Center of chest below chin",
            movement = "Bring palms together warmly with a gentle head nod",
            facialCue = "Bright, welcoming smile",
            exampleSentence = "Namaste! It is so nice to see you today.",
            parentTip = "Always make eye contact or give a gentle wave first before starting a signed greeting.",
            steps = listOf(
                SignStep("Join", "Press both open palms warmly together at your chest.", "0:00 – 0:05", MotionCue.PRAYER_PALMS),
                SignStep("Nod", "Offer a respectful, light bow of the head.", "0:05 – 0:09", MotionCue.HEART_TOUCH),
                SignStep("Smile", "Meet your partner's eyes with warmth.", "0:09 – 0:12", MotionCue.WAVE)
            ),
            cameraRubric = "Both flat palms pressed together cleanly at chest height in a classic Namaste greeting gesture with a warm smile."
        ),
        SignLesson(
            id = "greet_thank_you",
            packId = "greetings",
            title = "Thank You",
            hindiWord = "धन्यवाद (Dhanyavad)",
            phoneticHint = "Flat hand from chin extending gracefully forward",
            durationSec = 14,
            difficulty = "Beginner",
            handshape = "Flat open palm, fingers together",
            placement = "Fingertips lightly near chin/lips",
            movement = "Move palm forward and slightly down toward the other person",
            facialCue = "Appreciative, sincere smile",
            exampleSentence = "Thank You for sharing your notebook with me!",
            parentTip = "Avoid waving from too far away—bringing fingertips near the chin clearly distinguishes 'Thank You' from a casual wave.",
            steps = listOf(
                SignStep("Touch", "Place flat fingertips lightly near your chin.", "0:00 – 0:05", MotionCue.TAP_CHIN),
                SignStep("Extend", "Arc hand gracefully forward palm-up toward your friend.", "0:05 – 0:10", MotionCue.TWO_HAND_OPEN),
                SignStep("Appreciate", "Finish with a warm nod and sincere smile.", "0:10 – 0:14", MotionCue.HEART_TOUCH)
            ),
            cameraRubric = "One flat open hand held near the chin or extending forward palm-up toward the camera with a grateful smile."
        ),
        SignLesson(
            id = "greet_please",
            packId = "greetings",
            title = "Please",
            hindiWord = "कृपया (Kripaya)",
            phoneticHint = "Flat palm circling softly over the heart",
            durationSec = 14,
            difficulty = "Beginner",
            handshape = "Flat open palm pressed softly",
            placement = "Center of chest",
            movement = "Make two gentle circular rubs on your chest",
            facialCue = "Kind, polite, hopeful expression",
            exampleSentence = "Please wait for me near the library.",
            parentTip = "Slow, gentle circles feel polite; rushed circles can look urgent or stressed.",
            steps = listOf(
                SignStep("Place", "Rest your flat palm lightly on the center of your chest.", "0:00 – 0:05", MotionCue.HEART_TOUCH),
                SignStep("Circle", "Rub gently in two smooth clockwise circles.", "0:05 – 0:10", MotionCue.CIRCULAR_CHEST),
                SignStep("Warmth", "Keep shoulders relaxed and smile kindly.", "0:10 – 0:14", MotionCue.HEART_TOUCH)
            ),
            cameraRubric = "Flat open palm resting squarely on the center of the chest in a polite gesture with relaxed shoulders and kind expression."
        ),
        SignLesson(
            id = "greet_sorry",
            packId = "greetings",
            title = "Sorry",
            hindiWord = "माफ़ कीजिए (Maaf Kijiye)",
            phoneticHint = "Soft fist circling gently over chest with empathetic face",
            durationSec = 15,
            difficulty = "Beginner",
            handshape = "Closed gentle fist",
            placement = "Center of chest over heart",
            movement = "Circle softly over your heart twice",
            facialCue = "Empathetic, sincere expression (subtle tilted head)",
            exampleSentence = "I am Sorry I bumped your pencil box!",
            parentTip = "Facial expression makes 'Sorry' believable—keep your brows gently drawn and posture soft rather than smiling.",
            steps = listOf(
                SignStep("Shape", "Close your dominant hand into a relaxed fist.", "0:00 – 0:05", MotionCue.HEART_TOUCH),
                SignStep("Circle", "Trace gentle circles over your heart area.", "0:05 – 0:10", MotionCue.CIRCULAR_CHEST),
                SignStep("Sincerity", "Show genuine empathy with a soft slight nod.", "0:10 – 0:15", MotionCue.CROSS_ARMS)
            ),
            cameraRubric = "Closed soft fist placed over the heart/chest center with an empathetic, sincere (non-smiling) facial expression."
        ),
        SignLesson(
            id = "greet_good",
            packId = "greetings",
            title = "Good / Well Done",
            hindiWord = "अच्छा (Accha)",
            phoneticHint = "Crisp thumbs-up with bright encouraging expression",
            durationSec = 12,
            difficulty = "Beginner",
            handshape = "Closed fist with thumb extended straight upward",
            placement = "Chest to shoulder height",
            movement = "Present cleanly forward with a tiny confident lift",
            facialCue = "Encouraging smile and clear nod",
            exampleSentence = "That drawing is so Good—well done!",
            parentTip = "Celebration signs build huge confidence in kids—use 'GOOD' generously whenever classmates try signing together!",
            steps = listOf(
                SignStep("Shape", "Make a relaxed fist with thumb pointing up.", "0:00 – 0:04", MotionCue.THUMBS_UP),
                SignStep("Lift", "Hold confidently at chest height.", "0:04 – 0:08", MotionCue.RAISE_HAND),
                SignStep("Cheer", "Add a bright nod and encouraging smile.", "0:08 – 0:12", MotionCue.THUMBS_UP)
            ),
            cameraRubric = "Clear thumbs-up gesture held cleanly at chest or shoulder height with an upbeat smile."
        ),
        SignLesson(
            id = "greet_happy",
            packId = "greetings",
            title = "Happy",
            hindiWord = "खुश (Khush)",
            phoneticHint = "Brush open hands gently upward twice on chest",
            durationSec = 14,
            difficulty = "Beginner",
            handshape = "Both flat open palms",
            placement = "Chest area moving upward",
            movement = "Lightly brush upward over chest twice like joy rising",
            facialCue = "Joyful, bright smile",
            exampleSentence = "I am so Happy we are in the same class!",
            parentTip = "Let your joy shine in your face—in sign language, emotions are painted right across your smile and eyes.",
            steps = listOf(
                SignStep("Place", "Hold both flat palms lightly against your chest.", "0:00 – 0:05", MotionCue.HEART_TOUCH),
                SignStep("Brush", "Sweep gently upward twice with bouncy rhythm.", "0:05 – 0:10", MotionCue.RAISE_HAND),
                SignStep("Joy", "Pair with an unmistakable, beaming smile.", "0:10 – 0:14", MotionCue.WAVE)
            ),
            cameraRubric = "Open palm(s) held near the upper chest brushing upward lightly with a genuinely bright, joyful smile."
        )
    )

    fun packById(id: String): VocabPack? = packs.firstOrNull { it.id == id }

    fun lessonById(id: String): SignLesson? = lessons.firstOrNull { it.id == id }

    fun lessonsForPack(packId: String): List<SignLesson> =
        lessons.filter { it.packId == packId }
}
