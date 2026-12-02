package com.example.data

import com.example.model.BrainTopic
import com.example.model.ChartSpec
import com.example.model.DifficultyLevel
import com.example.model.GameMode
import com.example.model.Question

object DataAndMissionsBank {

    private val salesBarChart = ChartSpec.BarChartSpec(
        title = "Quarterly Book Sales (Units)",
        unit = "books",
        entries = listOf("Q1" to 120f, "Q2" to 180f, "Q3" to 150f, "Q4" to 250f)
    )

    private val budgetPieChart = ChartSpec.PieChartSpec(
        title = "Monthly Student Budget ($1,000 Total)",
        unit = "$",
        slices = listOf("Rent" to 45f, "Food" to 25f, "Study" to 15f, "Leisure" to 15f)
    )

    private val usersLineGraph = ChartSpec.LineGraphSpec(
        title = "Weekly Active Learners (in Hundreds)",
        unit = "×100",
        points = listOf("Mon" to 12f, "Tue" to 16f, "Wed" to 14f, "Thu" to 20f, "Fri" to 24f, "Sat" to 30f)
    )

    private val examTable = ChartSpec.TableSpec(
        title = "Mock Test Performance Summary",
        unit = "pts",
        headers = listOf("Subject", "Test 1", "Test 2", "Test 3"),
        rows = listOf(
            listOf("Math", "72", "80", "88"),
            listOf("Logic", "65", "75", "85"),
            listOf("Verbal", "78", "74", "82"),
            listOf("Data", "60", "72", "90")
        )
    )

    private val energyPieChart = ChartSpec.PieChartSpec(
        title = "Campus Energy Mix (2,000 MWh)",
        unit = "%",
        slices = listOf("Solar" to 40f, "Wind" to 30f, "Hydro" to 20f, "Gas" to 10f)
    )

    private val revenueBarChart = ChartSpec.BarChartSpec(
        title = "App Store Revenue (\$K)",
        unit = "\$K",
        entries = listOf("Jan" to 40f, "Feb" to 50f, "Mar" to 75f, "Apr" to 60f, "May" to 95f)
    )

    val dataInterpretationQuestions: List<Question> = listOf(
        // Bar Chart 1 (4)
        Question("di_1", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.BEGINNER,
            "What are the total book sales across all four quarters?",
            listOf("680", "700", "720", "750"), 1,
            "120 + 180 + 150 + 250 = 700 books.",
            "Sum the heights of Q1, Q2, Q3, and Q4 bars.", chartSpec = salesBarChart),
        Question("di_2", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.INTERMEDIATE,
            "By what percentage did sales increase from Q1 to Q2?",
            listOf("33.3%", "40%", "50%", "60%"), 2,
            "Increase = 180 - 120 = 60. Percentage = (60 / 120) × 100 = 50%.",
            "Divide the increase by Q1's value (120).", chartSpec = salesBarChart),
        Question("di_3", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.BEGINNER,
            "What is the average quarterly book sales?",
            listOf("165", "170", "175", "180"), 2,
            "Total = 700, divided by 4 quarters = 175 books.",
            "Divide the total of all 4 bars by 4.", chartSpec = salesBarChart),
        Question("di_4", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.ADVANCED,
            "Q4 sales are what fraction of the entire year's sales?",
            listOf("5/14", "1/3", "3/10", "2/7"), 0,
            "250 / 700 = 25 / 70 = 5 / 14.",
            "Simplify 250 / 700.", chartSpec = salesBarChart),

        // Pie Chart 1 (4)
        Question("di_5", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.BEGINNER,
            "How much money is spent on Rent each month?",
            listOf("$400", "$450", "$500", "$550"), 1,
            "45% of $1,000 = $450.",
            "Multiply the total budget ($1,000) by 45%.", chartSpec = budgetPieChart),
        Question("di_6", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.INTERMEDIATE,
            "How much MORE is spent on Food than on Study?",
            listOf("$50", "$100", "$150", "$200"), 1,
            "Food is 25% ($250) and Study is 15% ($150). Difference = $250 - $150 = $100.",
            "25% - 15% = 10% of $1,000.", chartSpec = budgetPieChart),
        Question("di_7", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.ADVANCED,
            "What central angle (in degrees) represents the Food slice?",
            listOf("72°", "80°", "90°", "108°"), 2,
            "25% of 360° = 0.25 × 360° = 90°.",
            "A full circle is 360 degrees.", chartSpec = budgetPieChart),
        Question("di_8", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.INTERMEDIATE,
            "What is the ratio of Rent to combined Study + Leisure spending?",
            listOf("4 : 3", "3 : 2", "5 : 3", "9 : 4"), 1,
            "Rent = 45%, Study + Leisure = 15% + 15% = 30%. Ratio 45 : 30 = 3 : 2.",
            "Divide both percentages by 15.", chartSpec = budgetPieChart),

        // Line Graph (4)
        Question("di_9", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.BEGINNER,
            "How many active learners were recorded on Thursday (in actual people, not hundreds)?",
            listOf("200", "1,600", "2,000", "2,400"), 2,
            "Thu = 20 on the ×100 scale -> 20 × 100 = 2,000 learners.",
            "Remember the unit is ×100.", chartSpec = usersLineGraph),
        Question("di_10", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.INTERMEDIATE,
            "What is the percentage increase in active learners from Monday to Saturday?",
            listOf("100%", "120%", "150%", "180%"), 2,
            "Mon = 12, Sat = 30. Increase = 18. (18 / 12) × 100 = 150%.",
            "Compute (30 - 12) ÷ 12.", chartSpec = usersLineGraph),
        Question("di_11", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.ADVANCED,
            "Between which two consecutive days was the percentage drop the only negative trend?",
            listOf("Mon to Tue", "Tue to Wed", "Wed to Thu", "Thu to Fri"), 1,
            "From Tuesday (16) to Wednesday (14) is the only downward segment on the graph.",
            "Look for where the line slopes downward.", chartSpec = usersLineGraph),
        Question("di_12", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.EXPERT,
            "What is the average daily active learners from Monday to Saturday?",
            listOf("1,850", "1,900", "1,933", "2,000"), 2,
            "Sum = 12+16+14+20+24+30 = 116 (×100 = 11,600). 11,600 ÷ 6 ≈ 1,933.",
            "Add all 6 points and divide by 6.", chartSpec = usersLineGraph),

        // Table (4)
        Question("di_13", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.BEGINNER,
            "Which subject showed the largest point improvement from Test 1 to Test 3?",
            listOf("Math", "Logic", "Verbal", "Data"), 3,
            "Data rose from 60 to 90 (+30 pts), beating Math (+16), Logic (+20), and Verbal (+4).",
            "Subtract Test 1 from Test 3 for each row.", chartSpec = examTable),
        Question("di_14", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.INTERMEDIATE,
            "What is the average score across all 4 subjects in Test 2?",
            listOf("74.25", "75.25", "76.00", "77.50"), 1,
            "Test 2 sum = 80 + 75 + 74 + 72 = 301. 301 ÷ 4 = 75.25.",
            "Sum the Test 2 column and divide by 4.", chartSpec = examTable),
        Question("di_15", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.ADVANCED,
            "What is the percentage improvement in Data from Test 1 to Test 3?",
            listOf("30%", "40%", "45%", "50%"), 3,
            "Gain = 90 - 60 = 30. Percentage = (30 / 60) × 100 = 50%.",
            "Divide the gain (30) by Test 1 score (60).", chartSpec = examTable),
        Question("di_16", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.EXPERT,
            "Which subject has the highest overall 3-test average?",
            listOf("Math", "Logic", "Verbal", "Data"), 0,
            "Math sum = 240 (avg 80), Verbal = 234 (78), Logic = 225 (75), Data = 222 (74).",
            "Add the 3 scores for each row.", chartSpec = examTable),

        // Energy Pie + Revenue Bar (4 -> Total 20 Data Interpretation!)
        Question("di_17", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.INTERMEDIATE,
            "How many MWh of campus energy come from Wind and Hydro combined?",
            listOf("800 MWh", "900 MWh", "1,000 MWh", "1,200 MWh"), 2,
            "Wind (30%) + Hydro (20%) = 50% of 2,000 MWh = 1,000 MWh.",
            "Add Wind and Hydro percentages first.", chartSpec = energyPieChart),
        Question("di_18", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.EXPERT,
            "If Gas (10%) is completely replaced by Solar, what will Solar's new share be?",
            listOf("45%", "50%", "55%", "60%"), 1,
            "40% + 10% = 50% of total energy.",
            "Add Gas's 10% directly to Solar's 40%.", chartSpec = energyPieChart),
        Question("di_19", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.INTERMEDIATE,
            "What is the total App Store revenue across Jan–May?",
            listOf("$300K", "$310K", "$320K", "$330K"), 2,
            "40 + 50 + 75 + 60 + 95 = $320K.",
            "Sum all 5 monthly bars.", chartSpec = revenueBarChart),
        Question("di_20", GameMode.DATA_INTERPRETATION, BrainTopic.DATA_INTERPRETATION, DifficultyLevel.ADVANCED,
            "From Feb to Mar, what was the percentage growth in revenue?",
            listOf("25%", "40%", "50%", "60%"), 2,
            "Feb=50, Mar=75 -> Gain=25. (25 / 50) × 100 = 50%.",
            "Compare March (75) against February (50).", chartSpec = revenueBarChart)
    )

    val realLifeMissionQuestions: List<Question> = listOf(
        // BEGINNER (6)
        Question("mis_1", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.BEGINNER,
            "Mission: Train Express\nA train travels at a steady 90 km/h. How far does it travel in 2 hours 30 minutes?",
            listOf("200 km", "215 km", "225 km", "240 km"), 2,
            "Distance = Speed × Time = 90 × 2.5 = 225 km.",
            "Convert 2 h 30 min to 2.5 hours.", missionTitle = "Express Rail", missionRewardLabel = "+45 XP Bonus"),
        Question("mis_2", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.BEGINNER,
            "Mission: Smart Checkout\nStore A sells a $120 tablet at 15% off. Store B sells the same tablet for $105 flat. Which saves more, and by how much?",
            listOf("Store A by $3", "Store B by $3", "Store A by $5", "Same price"), 0,
            "Store A = 120 × 0.85 = $102. Store B = $105. Store A is $3 cheaper.",
            "Compute 15% of 120 = 18, then subtract from 120.", missionTitle = "Discount Duel", missionRewardLabel = "+45 XP Bonus"),
        Question("mis_3", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.BEGINNER,
            "Mission: Cafe Split\nFour friends order 3 pizzas at $14 each and 4 drinks at $3 each. If they split the bill equally, how much does each pay?",
            listOf("$12.50", "$13.00", "$13.50", "$14.00"), 2,
            "Total = (3×14) + (4×3) = 42 + 12 = $54. Split 4 ways = 54 ÷ 4 = $13.50.",
            "Find the grand total first, then divide by 4.", missionTitle = "Bill Splitter", missionRewardLabel = "+40 XP Bonus"),
        Question("mis_4", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.BEGINNER,
            "Mission: Morning Run\nA runner completes a 6 km loop in 30 minutes. What is her average speed in km/h?",
            listOf("10 km/h", "12 km/h", "14 km/h", "15 km/h"), 1,
            "30 minutes = 0.5 hours. Speed = 6 ÷ 0.5 = 12 km/h.",
            "Double the 30-minute distance to get 1 hour.", missionTitle = "Pace Tracker", missionRewardLabel = "+40 XP Bonus"),
        Question("mis_5", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.BEGINNER,
            "Mission: Age Riddle\nLiam is 12 years old and his mother is 3 times as old. In how many years will his mother be twice as old as Liam?",
            listOf("8 years", "10 years", "12 years", "14 years"), 2,
            "Mother is 36. Let years = y: 36 + y = 2(12 + y) -> 36 + y = 24 + 2y -> y = 12.",
            "Notice the age gap is 24 years; when Liam is 24, Mom is 48!", missionTitle = "Time Capsule", missionRewardLabel = "+50 XP Bonus"),
        Question("mis_6", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.BEGINNER,
            "Mission: Paint Crew\nOne painter can paint a room in 6 hours. How long will 2 identical painters take working together?",
            listOf("2 hours", "3 hours", "4 hours", "12 hours"), 1,
            "2 painters double the rate, halving the time: 6 ÷ 2 = 3 hours.",
            "More workers means less time.", missionTitle = "Studio Refresh", missionRewardLabel = "+40 XP Bonus"),

        // INTERMEDIATE (6)
        Question("mis_7", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.INTERMEDIATE,
            "Mission: Highway Catch-Up\nA bus leaves at 8:00 AM at 60 km/h. A car leaves from the same spot at 9:00 AM at 80 km/h. When does the car catch the bus?",
            listOf("11:00 AM", "11:30 AM", "12:00 PM", "12:30 PM"), 2,
            "At 9:00 AM the bus has a 60 km head start. Relative speed = 80 - 60 = 20 km/h -> 60 ÷ 20 = 3 hours -> 9:00 AM + 3 h = 12:00 PM.",
            "Use relative speed = 80 - 60 = 20 km/h.", missionTitle = "Highway Pursuit", missionRewardLabel = "+60 XP Bonus"),
        Question("mis_8", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.INTERMEDIATE,
            "Mission: Budget Planner\nMaya spends 35% of her monthly income on rent, 25% on food, and saves the remaining $800. What is her monthly income?",
            listOf("$1,600", "$1,800", "$2,000", "$2,400"), 2,
            "Savings = 100% - (35% + 25%) = 40%. 40% of Income = $800 -> Income = 800 ÷ 0.40 = $2,000.",
            "$800 represents 40% of her income.", missionTitle = "Monthly Ledger", missionRewardLabel = "+55 XP Bonus"),
        Question("mis_9", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.INTERMEDIATE,
            "Mission: Dual Pipe Tank\nPipe A fills a tank in 6 hours; Pipe B fills it in 3 hours. How long to fill the tank if both open together?",
            listOf("1.5 hours", "2 hours", "2.5 hours", "4.5 hours"), 1,
            "Combined rate = 1/6 + 1/3 = 3/6 = 1/2 tank/hour -> Time = 2 hours.",
            "Add their hourly fractions: 1/6 + 1/3.", missionTitle = "Hydro Control", missionRewardLabel = "+60 XP Bonus"),
        Question("mis_10", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.INTERMEDIATE,
            "Mission: Family Ages\nThe sum of ages of a father and son is 56. Four years ago, the father was 3 times as old as the son. How old is the son now?",
            listOf("12", "14", "16", "18"), 2,
            "4 years ago sum = 56 - 8 = 48. Father:Son = 3:1 -> Son was 48÷4 = 12 -> Now Son = 12 + 4 = 16.",
            "Subtract 4 years from BOTH people when going 4 years back.", missionTitle = "Generations", missionRewardLabel = "+60 XP Bonus"),
        Question("mis_11", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.INTERMEDIATE,
            "Mission: Bulk Grocery\nPack X has 500 g of coffee for $8.00. Pack Y has 750 g for $11.25. Which is better value per kg?",
            listOf("Pack X ($16/kg)", "Pack Y ($15/kg)", "Pack Y ($14/kg)", "Equal value"), 1,
            "Pack X = $8 × 2 = $16/kg. Pack Y = $11.25 ÷ 0.75 = $15/kg -> Pack Y is cheaper.",
            "Scale both packs to 1,000 g (1 kg).", missionTitle = "Unit Price Pro", missionRewardLabel = "+55 XP Bonus"),
        Question("mis_12", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.INTERMEDIATE,
            "Mission: Flight Window\nA plane covers 1,350 km in 1 hour 30 minutes. How far will it fly in 2 hours 20 minutes at the same speed?",
            listOf("1,950 km", "2,000 km", "2,100 km", "2,250 km"), 2,
            "Speed = 1350 ÷ 1.5 = 900 km/h. 2 h 20 min = 7/3 hours -> 900 × (7/3) = 2,100 km.",
            "Find speed in km/h first: 1350 ÷ 1.5.", missionTitle = "Jet Stream", missionRewardLabel = "+60 XP Bonus"),

        // ADVANCED (5)
        Question("mis_13", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.ADVANCED,
            "Mission: Round-Trip Speed\nYou drive to a city at 60 km/h and return via the same route at 40 km/h. What is your average speed for the whole trip?",
            listOf("45 km/h", "48 km/h", "50 km/h", "52 km/h"), 1,
            "Harmonic mean = 2×60×40 / (60+40) = 4800 / 100 = 48 km/h.",
            "Average speed is Total Distance ÷ Total Time, NOT (60+40)/2.", missionTitle = "Round-Trip Trap", missionRewardLabel = "+75 XP Bonus"),
        Question("mis_14", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.ADVANCED,
            "Mission: River Ferry\nA boat goes 18 km/h in still water. On a river flowing at 3 km/h, how long does a 45 km round trip (downstream + upstream) take?",
            listOf("4.8 hours", "5.0 hours", "5.14 hours", "5.5 hours"), 2,
            "Downstream = 21 km/h (45/21 = 15/7 h). Upstream = 15 km/h (45/15 = 3 h). Wait: let's compute 15/7 + 3 = 36/7 ≈ 5.14 hours!",
            "Downstream speed = 18+3, Upstream speed = 18-3.", missionTitle = "River Current", missionRewardLabel = "+75 XP Bonus"),
        Question("mis_15", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.ADVANCED,
            "Mission: Team Sprint\nAlice finishes a task in 10 days, Bob in 15 days. They work together for 4 days, then Alice leaves. How many more days does Bob need to finish?",
            listOf("4 days", "5 days", "6 days", "7 days"), 1,
            "In 4 days they do 4×(1/10 + 1/15) = 4×(1/6) = 2/3. Remaining = 1/3. Bob alone needs (1/3) ÷ (1/15) = 5 days.",
            "Compute how much work remains after 4 days.", missionTitle = "Sprint Relay", missionRewardLabel = "+80 XP Bonus"),
        Question("mis_16", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.ADVANCED,
            "Mission: Loyalty Card\nA store card costs $25/year and gives 10% off all purchases. What is the minimum annual spending needed to break even?",
            listOf("$200", "$225", "$250", "$300"), 2,
            "10% of Spend >= $25 -> Spend >= 25 ÷ 0.10 = $250.",
            "When does 10% savings equal the $25 fee?", missionTitle = "Break-Even Point", missionRewardLabel = "+70 XP Bonus"),
        Question("mis_17", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.ADVANCED,
            "Mission: Commute Clock\nWalking at 4 km/h, Sam arrives 10 minutes late. Walking at 6 km/h, he arrives 5 minutes early. How far is his office?",
            listOf("2.5 km", "3.0 km", "3.5 km", "4.0 km"), 1,
            "Time diff = 15 min = 0.25 h. d/4 - d/6 = 0.25 -> d/12 = 0.25 -> d = 3.0 km.",
            "Difference between 10 min late and 5 min early is 15 minutes (1/4 hour).", missionTitle = "Commute Timing", missionRewardLabel = "+80 XP Bonus"),

        // EXPERT (3 -> Total 20 Real-Life Missions!)
        Question("mis_18", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.EXPERT,
            "Mission: Crossing Trains\nTwo trains of lengths 120 m and 180 m run toward each other at 54 km/h and 36 km/h. How many seconds to completely cross each other?",
            listOf("10 sec", "12 sec", "15 sec", "18 sec"), 1,
            "Total distance = 120 + 180 = 300 m. Combined speed = 90 km/h = 25 m/s. Time = 300 ÷ 25 = 12 sec.",
            "Convert 90 km/h to m/s by multiplying by 5/18.", missionTitle = "Rail Junction", missionRewardLabel = "+100 XP Bonus"),
        Question("mis_19", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.EXPERT,
            "Mission: Leak & Pump\nA pump fills a pool in 4 hours, but a drain leak empties a full pool in 12 hours. With both open, how long to fill the pool?",
            listOf("5 hours", "6 hours", "7 hours", "8 hours"), 1,
            "Net rate = 1/4 - 1/12 = 2/12 = 1/6 pool/hour -> 6 hours.",
            "Subtract the leak rate from the fill rate.", missionTitle = "Reservoir Valve", missionRewardLabel = "+95 XP Bonus"),
        Question("mis_20", GameMode.REAL_LIFE_MISSIONS, BrainTopic.PROBLEM_SOLVING, DifficultyLevel.EXPERT,
            "Mission: Startup Equity\nAn investor puts $60,000 into a startup for 15% equity. At that same valuation, what is the total company worth?",
            listOf("$350,000", "$400,000", "$450,000", "$600,000"), 1,
            "15% = $60,000 -> 1% = $4,000 -> 100% = $400,000.",
            "Divide $60,000 by 0.15.", missionTitle = "Venture Valuation", missionRewardLabel = "+95 XP Bonus")
    )
}
