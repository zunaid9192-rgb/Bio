package com.example.data

object BioSeedChapters {
    val chapters: List<BioChapter> = listOf(
        BioChapter(
            id = 1,
            numberLabel = BiText("অধ্যায় ১", "Ch 01"),
            title = BiText("জীবনপাঠ", "Lessons on Life"),
            summary = BiText(
                "জীববিজ্ঞানের শাখা, শ্রেণিবিন্যাস, দ্বিপদ নামকরণ ও পাঁচ রাজ্য ধারণা।",
                "Branches of biology, taxonomy, binomial nomenclature, and the five-kingdom classification."
            ),
            difficulty = "Easy",
            estimatedMinutes = 25,
            sections = listOf(
                ChapterSection(
                    heading = BiText("দ্বিপদ নামকরণ (Binomial Nomenclature)", "Binomial Nomenclature"),
                    body = BiText(
                        "ক্যারোলাস লিনিয়াস জীবের নামকরণের জন্য দ্বিপদ নামকরণ পদ্ধতি প্রবর্তন করেন। প্রতিটি জীবের বৈজ্ঞানিক নামে দুটি অংশ থাকে: প্রথমটি গণ (Genus) এবং দ্বিতীয়টি প্রজাতি (Species)। যেমন মানুষের বৈজ্ঞানিক নাম Homo sapiens এবং ধানের নাম Oryza sativa।",
                        "Carolus Linnaeus introduced binomial nomenclature. Each scientific name has two parts: Genus (capitalized) followed by species (lowercase), italicized or underlined. Example: Homo sapiens (human), Oryza sativa (rice)."
                    ),
                    examTip = BiText("হাতে লেখার সময় গণ ও প্রজাতির নিচে আলাদা আলাদা দাগ দিতে হয়।", "Underline Genus and species separately when handwritten.")
                ),
                ChapterSection(
                    heading = BiText("পাঁচ রাজ্য শ্রেণিবিন্যাস", "Five-Kingdom System"),
                    body = BiText(
                        "আর. এইচ. হুইটেকার জীবজগৎকে পাঁচটি রাজ্যে ভাগ করেন: মনেরা, প্রোটিস্টা, ফানজাই, প্লান্টি এবং অ্যানিমেলিয়া। পরে মার্গুলিস এটিকে দুটি সুপার কিংডম (প্রোক্যারিওটা ও ইউক্যারিওটা)-এ বিন্যস্ত করেন।",
                        "R. H. Whittaker classified living organisms into Monera, Protista, Fungi, Plantae, and Animalia. Margulis grouped them under two superkingdoms: Prokaryota and Eukaryota."
                    ),
                    examTip = BiText("কোন রাজ্যে কোষপ্রাচীর কাইটিন নির্মিত? উত্তর: ফানজাই।", "Fungi cell walls are made of chitin—frequent board MCQ!")
                )
            ),
            keyTerms = listOf(
                BiText("শ্রেণিবিন্যাসবিদ্যা", "Taxonomy") to BiText("জীবের নামকরণ, শনাক্তকরণ ও শ্রেণিবিন্যাস নিয়ে আলোচনার শাখা।", "Branch of biology dealing with naming, identifying, and classifying organisms."),
                BiText("দ্বিপদ নামকরণ", "Binomial Name") to BiText("গণ ও প্রজাতি মিলিয়ে দুটি ল্যাটিন শব্দে বৈজ্ঞানিক নাম।", "Two-word Latin scientific name: Genus + species.")
            )
        ),
        BioChapter(
            id = 2,
            numberLabel = BiText("অধ্যায় ২", "Ch 02"),
            title = BiText("জীবকোষ ও টিস্যু", "Cells & Tissues"),
            summary = BiText(
                "উদ্ভিদ ও প্রাণিকোষের অঙ্গাণু, মাইটোকন্ড্রিয়া, প্লাস্টিড, নিউক্লিয়াস ও উদ্ভিদ-প্রাণি টিস্যু।",
                "Organelles of plant and animal cells, mitochondria, plastids, nucleus, and tissues."
            ),
            difficulty = "Medium",
            estimatedMinutes = 40,
            sections = listOf(
                ChapterSection(
                    heading = BiText("মাইটোকন্ড্রিয়া — কোষের শক্তিঘর", "Mitochondria — Powerhouse"),
                    body = BiText(
                        "মাইটোকন্ড্রিয়া দ্বিস্তরবিশিষ্ট ঝিল্লি দ্বারা আবৃত। এর ভেতরের ঝিল্লি ভাঁজ হয়ে ক্রিস্টি (Cristae) গঠন করে, যেখানে অক্সিজোম থাকে। সবাত শ্বসনের মাধ্যমে এখানেই ATP উৎপন্ন হয়।",
                        "Mitochondria have double membranes; the inner membrane folds into cristae bearing ATP synthase (oxysomes). Most cellular ATP is generated here via aerobic respiration."
                    ),
                    examTip = BiText("ক্রিস্টি ও ক্রেবস চক্রের অবস্থান সংক্রান্ত MCQ প্রতি বছর আসে।", "Cristae and Krebs cycle location appear in almost every SSC exam.")
                ),
                ChapterSection(
                    heading = BiText("প্লাস্টিড ও কোষপ্রাচীর", "Plastids & Cell Wall"),
                    body = BiText(
                        "প্লাস্টিড কেবল উদ্ভিদকোষে পাওয়া যায়। ক্লোরোপ্লাস্ট (সবুজ), ক্রোমোপ্লাস্ট (রঙিন) ও লিউকোপ্লাস্ট (বর্ণহীন)। উদ্ভিদের কোষপ্রাচীর সেলুলোজ নির্মিত।",
                        "Plastids occur in plant cells: chloroplasts (photosynthesis), chromoplasts (color), leucoplasts (storage). Plant cell walls are composed of cellulose."
                    ),
                    examTip = BiText("প্লাস্টিড ও বৃহৎ কোষগহ্বর উদ্ভিদকোষের প্রধান বৈশিষ্ট্য।", "Plastids + large central vacuole distinguish plant cells from animal cells.")
                )
            ),
            keyTerms = listOf(
                BiText("মাইটোকন্ড্রিয়া", "Mitochondria") to BiText("কোষের শক্তিঘর, যেখানে শ্বসনের মাধ্যমে ATP তৈরি হয়।", "Powerhouse of the cell that generates ATP through cellular respiration."),
                BiText("ক্লোরোপ্লাস্ট", "Chloroplast") to BiText("ক্লোরোফিলযুক্ত সবুজ প্লাস্টিড, যেখানে সালোকসংশ্লেষণ ঘটে।", "Green plastid containing chlorophyll where photosynthesis occurs.")
            )
        ),
        BioChapter(
            id = 3,
            numberLabel = BiText("অধ্যায় ৩", "Ch 03"),
            title = BiText("কোষ বিভাজন", "Cell Division"),
            summary = BiText(
                "অ্যামাইটোসিস, মাইটোসিসের ৫টি ধাপ এবং মিয়োসিস ও ক্রসিং ওভারের গুরুত্ব।",
                "Amitosis, the 5 stages of mitosis, and meiosis with crossing over."
            ),
            difficulty = "Medium",
            estimatedMinutes = 30,
            sections = listOf(
                ChapterSection(
                    heading = BiText("মাইটোসিস (সমীকরণিক বিভাজন)", "Mitosis (Equational Division)"),
                    body = BiText(
                        "দেহকোষে মাইটোসিস ঘটে এবং ক্রোমোজোম সংখ্যা অপরিবর্তিত থাকে (2n -> 2n)। এর ধাপসমূহ: প্রোফেজ, প্রো-মেটাফেজ, মেটাফেজ, অ্যানাফেজ ও টেলোফেজ।",
                        "Occurs in somatic cells keeping chromosome count constant (2n -> 2n). Phases: Prophase, Prometaphase, Metaphase, Anaphase, Telophase."
                    ),
                    examTip = BiText("মেটাফেজ ধাপে ক্রোমোজোম বিষুবীয় অঞ্চলে সবচেয়ে স্পষ্ট দেখা যায়।", "Chromosomes align at the equator and are clearest in Metaphase.")
                ),
                ChapterSection(
                    heading = BiText("মিয়োসিস (হ্রাসমূলক বিভাজন)", "Meiosis (Reductional Division)"),
                    body = BiText(
                        "জনন মাতৃকোষে মিয়োসিস ঘটে (2n -> n)। এতে একটি কোষ থেকে চারটি অপত্য কোষ তৈরি হয় এবং ক্রসিং ওভারের ফলে জিনের পুনর্বিন্যাস ঘটে।",
                        "Occurs in germ cells (2n -> n), producing 4 haploid gametes. Crossing over creates genetic variation."
                    ),
                    examTip = BiText("অ্যানাফেজ-১ ও ক্রসিং ওভার সৃজনশীল প্রশ্নের জন্য খুবই গুরুত্বপূর্ণ।", "Remember crossing over occurs in Prophase I (Pachytene).")
                )
            ),
            keyTerms = listOf(
                BiText("মাইটোসিস", "Mitosis") to BiText("দেহকোষের সমীকরণিক বিভাজন যেখানে ২টি অভিন্ন কোষ তৈরি হয়।", "Equational division producing 2 genetically identical diploid cells."),
                BiText("মিয়োসিস", "Meiosis") to BiText("হ্রাসমূলক বিভাজন যা জননকোষে ক্রোমোজোম সংখ্যা অর্ধেক করে।", "Reductional division halving chromosome number for gametes.")
            )
        ),
        BioChapter(
            id = 4,
            numberLabel = BiText("অধ্যায় ৪", "Ch 04"),
            title = BiText("জীবনীশক্তি", "Bioenergetics"),
            summary = BiText(
                "ATP, সালোকসংশ্লেষণের আলোক ও অন্ধকার পর্যায়, সবাত ও অবাত শ্বসন।",
                "ATP energy currency, light & dark reactions of photosynthesis, aerobic & anaerobic respiration."
            ),
            difficulty = "Hard",
            estimatedMinutes = 45,
            sections = listOf(
                ChapterSection(
                    heading = BiText("সালোকসংশ্লেষণ (Photosynthesis)", "Photosynthesis"),
                    body = BiText(
                        "6CO2 + 12H2O -> C6H12O6 + 6O2 + 6H2O। আলোক পর্যায়ে ATP ও NADPH2 উৎপন্ন হয় (গ্রানায়) এবং অন্ধকার পর্যায়ে ক্যালভিন চক্রে শর্করা তৈরি হয় (স্ট্রোমায়)।",
                        "6CO2 + 12H2O -> C6H12O6 + 6O2 + 6H2O. Light reaction produces ATP & NADPH in grana; Calvin cycle fixes CO2 into glucose in stroma."
                    ),
                    examTip = BiText("সবুজ আলোর চেয়ে লাল ও নীল আলোতে সালোকসংশ্লেষণ বেশি হয়।", "Red and blue wavelengths maximize photosynthesis rate.")
                ),
                ChapterSection(
                    heading = BiText("সবাত বনাম অবাত শ্বসন", "Aerobic vs Anaerobic Respiration"),
                    body = BiText(
                        "সবাত শ্বসনে ১ অণু গ্লুকোজ থেকে ৩৮টি ATP উৎপন্ন হয়। অবাত শ্বসনে অক্সিজেন ছাড়া মাত্র ২টি ATP উৎপন্ন হয়।",
                        "Complete oxidation of 1 glucose yields 38 ATP aerobically vs only 2 ATP anaerobically."
                    ),
                    examTip = BiText("গ্লাইকোলাইসিস ঘটে সাইটোপ্লাজমে, ক্রেবস চক্র মাইটোকন্ড্রিয়ায়।", "Glycolysis = cytoplasm; Krebs cycle = mitochondrial matrix.")
                )
            ),
            keyTerms = listOf(
                BiText("সালোকসংশ্লেষণ", "Photosynthesis") to BiText("সূর্যালোক ও ক্লোরোফিলের সাহায্যে শর্করা তৈরির জৈব প্রক্রিয়া।", "Process converting light energy, CO2, and water into glucose and O2."),
                BiText("ATP", "ATP") to BiText("অ্যাডিনোসিন ট্রাইফসফেট — কোষের জৈব মুদ্রা বা এনার্জি কারেন্সি।", "Adenosine Triphosphate — universal energy currency of living cells.")
            )
        ),
        BioChapter(
            id = 5,
            numberLabel = BiText("অধ্যায় ৫", "Ch 05"),
            title = BiText("খাদ্য, পুষ্টি এবং পরিপাক", "Food, Nutrition & Digestion"),
            summary = BiText(
                "উদ্ভিদের খনিজ পুষ্টি, BMI/BMR হিসাব, পরিপাকতন্ত্র ও এনজাইমের ভূমিকা।",
                "Plant mineral nutrition, BMI/BMR calculations, digestive system, and enzyme action."
            ),
            difficulty = "Medium",
            estimatedMinutes = 35,
            sections = listOf(
                ChapterSection(
                    heading = BiText("পরিপাক ও এনজাইম", "Digestion & Enzymes"),
                    body = BiText(
                        "মুখে টায়ালিন শ্বেতসারকে মল্টোজে, পাকস্থলীতে পেপসিন আমিষকে পলিপেপটাইডে এবং ক্ষুদ্রান্ত্রে লাইপেজ স্নেহকে ফ্যাটি অ্যাসিড ও গ্লিসারলে রূপান্তর করে।",
                        "Ptyalin (mouth) breaks starch to maltose; Pepsin (stomach, acidic pH ~2) digests protein; Lipase (small intestine) digests fats."
                    ),
                    examTip = BiText("BMI = ওজন (কেজি) / [উচ্চতা (মিটার)]² — গ ও ঘ প্রশ্নে খুব আসে।", "BMI = weight(kg) / height(m)²; healthy range is 18.5–24.9.")
                )
            ),
            keyTerms = listOf(
                BiText("এনজাইম", "Enzyme") to BiText("প্রোটিনধর্মী জৈব অনুঘটক যা পরিপাক ও বিক্রিয়াকে ত্বরান্বিত করে।", "Biological protein catalyst that speeds up digestion at optimal pH and temperature.")
            )
        ),
        BioChapter(
            id = 6,
            numberLabel = BiText("অধ্যায় ৬", "Ch 06"),
            title = BiText("জীবে পরিবহন", "Transport in Organisms"),
            summary = BiText(
                "অভিস্রবণ, প্রস্বেদন, রক্তের উপাদান, ব্লাড গ্রুপ ও মানব হৃৎপিণ্ডের রক্ত সঞ্চালন।",
                "Osmosis, transpiration, blood components, ABO blood groups, and human heart circulation."
            ),
            difficulty = "Hard",
            estimatedMinutes = 40,
            sections = listOf(
                ChapterSection(
                    heading = BiText("মানব হৃৎপিণ্ড ও রক্ত সংবহন", "Human Heart & Circulation"),
                    body = BiText(
                        "মানব হৃৎপিণ্ড ৪ প্রকোষ্ঠবিশিষ্ট: ডান ও বাম অলিন্দ এবং ডান ও বাম নিলয়। ডান অংশে CO2 যুক্ত এবং বাম অংশে O2 যুক্ত রক্ত প্রবাহিত হয়।",
                        "Four-chambered pump: right chambers carry deoxygenated blood to lungs; left chambers pump oxygenated blood to the entire body."
                    ),
                    examTip = BiText("ধমনি সাধারণত অক্সিজেনযুক্ত রক্ত বহন করে (ব্যতিক্রম: পালমোনারি ধমনি)।", "Exception MCQ: Pulmonary artery carries CO2-rich blood.")
                )
            ),
            keyTerms = listOf(
                BiText("অভিস্রবণ", "Osmosis") to BiText("বৈষম্যভেদ্য পর্দার মধ্য দিয়ে কম ঘনত্ব থেকে বেশি ঘনত্বে দ্রাবকের চলাচল।", "Movement of water across a semipermeable membrane from hypotonic to hypertonic solution.")
            )
        ),
        BioChapter(
            id = 7,
            numberLabel = BiText("অধ্যায় ৭", "Ch 07"),
            title = BiText("গ্যাসীয় বিনিময়", "Gaseous Exchange"),
            summary = BiText(
                "পত্ররন্ধ্র, ফুসফুস, অ্যালভিওলাস ও শ্বাসক্রিয়ার কৌশল।",
                "Stomata, lungs, alveoli gas diffusion, and breathing mechanics."
            ),
            difficulty = "Easy",
            estimatedMinutes = 25,
            sections = listOf(
                ChapterSection(
                    heading = BiText("অ্যালভিওলাস ও শ্বাসপ্রশ্বাস", "Alveoli & Breathing"),
                    body = BiText(
                        "ফুসফুসের ক্ষুদ্রতম বায়ুথলি হলো অ্যালভিওলাস। ব্যাপন প্রক্রিয়ায় এখানে অক্সিজেন রক্তে প্রবেশ করে এবং কার্বন ডাই অক্সাইড বাইরে নির্গত হয়।",
                        "Alveoli are thin-walled air sacs surrounded by capillaries where O2 enters blood and CO2 leaves via simple diffusion."
                    ),
                    examTip = BiText("ধূমপানের ফলে অ্যালভিওলাস ক্ষতিগ্রস্ত হয়ে এমফাইসিমা হয়।", "Emphysema damages alveolar walls, reducing gas-exchange area.")
                )
            ),
            keyTerms = listOf(
                BiText("অ্যালভিওলাস", "Alveolus") to BiText("ফুসফুসের গ্যাস বিনিময়ের কার্যকরী বায়ুথলি।", "Tiny lung sac where O2 and CO2 exchange occurs.")
            )
        ),
        BioChapter(
            id = 8,
            numberLabel = BiText("অধ্যায় ৮", "Ch 08"),
            title = BiText("রেচন প্রক্রিয়া", "Excretory System"),
            summary = BiText(
                "বৃক্ক, নেফ্রনের গঠন, মূত্র তৈরি ও ডায়ালাইসিস।",
                "Kidneys, nephron structure, urine formation, and dialysis."
            ),
            difficulty = "Medium",
            estimatedMinutes = 30,
            sections = listOf(
                ChapterSection(
                    heading = BiText("নেফ্রন — বৃক্কের একক", "Nephron — Unit of Kidney"),
                    body = BiText(
                        "প্রতিটি বৃক্কে প্রায় ১০–১২ লক্ষ নেফ্রন থাকে। বোম্যান্স ক্যাপসুল ও গ্লোমেরুলাস মিলে ম্যালপিজিয়ান অঙ্গ তৈরি করে যেখানে রক্ত ছাঁকা হয়।",
                        "Each kidney contains ~1 million nephrons. Glomerulus + Bowman's capsule perform ultrafiltration to form urine."
                    ),
                    examTip = BiText("নেফ্রনের চিহ্নিত চিত্র CQ পরীক্ষায় অত্যন্ত গুরুত্বপূর্ণ।", "Nephron diagram labeling is a high-frequency CQ task.")
                )
            ),
            keyTerms = listOf(
                BiText("নেফ্রন", "Nephron") to BiText("বৃক্কের গঠন ও কাজের একক যা রক্ত পরিশোধন করে।", "Structural and functional filtration unit of the kidney.")
            )
        ),
        BioChapter(
            id = 9,
            numberLabel = BiText("অধ্যায় ৯", "Ch 09"),
            title = BiText("দৃঢ়তা প্রদান ও চলন", "Firmness & Locomotion"),
            summary = BiText(
                "মানব কঙ্কালতন্ত্রের ২০৬টি অস্থি, তরুণাস্থি, অস্থিসন্ধি ও পেশির ক্রিয়া।",
                "206 bones of the human skeleton, cartilage, joints, and antagonistic muscles."
            ),
            difficulty = "Medium",
            estimatedMinutes = 25,
            sections = listOf(
                ChapterSection(
                    heading = BiText("কঙ্কালতন্ত্র ও সাইনোভিয়াল সন্ধি", "Skeleton & Joints"),
                    body = BiText(
                        "পূর্ণবয়স্ক মানুষের কঙ্কালতন্ত্রে ২০৬টি হাড় থাকে। বাইসেপস ও ট্রাইসেপস বিপরীতমুখী পেশির মতো কাজ করে হাত ভাঁজ ও সোজা করে।",
                        "The adult human skeleton has 206 bones. Biceps and triceps act antagonistically to flex and extend the arm."
                    ),
                    examTip = BiText("টেন্ডন পেশিকে হাড়ের সাথে এবং লিগামেন্ট হাড়কে হাড়ের সাথে যুক্ত করে।", "Tendon = muscle to bone; Ligament = bone to bone.")
                )
            ),
            keyTerms = listOf(
                BiText("সাইনোভিয়াল ফ্লুইড", "Synovial Fluid") to BiText("অস্থিসন্ধির ঘর্ষণ কমানোর পিচ্ছিল তরল।", "Lubricating fluid reducing friction inside movable joints.")
            )
        ),
        BioChapter(
            id = 10,
            numberLabel = BiText("অধ্যায় ১০", "Ch 10"),
            title = BiText("সমন্বয়", "Coordination"),
            summary = BiText(
                "উদ্ভিদের হরমোন, মস্তিষ্ক, নিউরন, প্রতিবর্ত ক্রিয়া ও অন্তঃক্ষরা গ্রন্থি।",
                "Plant hormones, brain, neurons, reflex arc, and endocrine glands."
            ),
            difficulty = "Hard",
            estimatedMinutes = 35,
            sections = listOf(
                ChapterSection(
                    heading = BiText("নিউরন ও সিন্যাপস", "Neuron & Synapse"),
                    body = BiText(
                        "স্নায়ুতন্ত্রের একক হলো নিউরন। কোষদেহ, ডেনড্রাইট ও অ্যাক্সন নিয়ে এটি গঠিত। দুটি নিউরনের সংযোগস্থলকে সিন্যাপস বলে।",
                        "Neurons transmit electrical impulses via cell body, dendrites, and axon. The junction between two neurons is a synapse."
                    ),
                    examTip = BiText("ইনসুলিন অগ্ন্যাশয় থেকে নিঃসৃত হয়ে রক্তের গ্লুকোজ নিয়ন্ত্রণ করে।", "Insulin (from pancreas) regulates blood glucose levels.")
                )
            ),
            keyTerms = listOf(
                BiText("নিউরন", "Neuron") to BiText("স্নায়ুতন্ত্রের গঠন ও কাজের একক।", "Structural and functional signaling unit of the nervous system.")
            )
        ),
        BioChapter(
            id = 11,
            numberLabel = BiText("অধ্যায় ১১", "Ch 11"),
            title = BiText("জীবের প্রজনন", "Reproduction in Organisms"),
            summary = BiText(
                "ফুলের অংশ, পরাগায়ন, নিষেক, মানব প্রজনন ও ভ্রূণ বিকাশ।",
                "Flower parts, pollination, fertilization, human reproduction, and embryonic development."
            ),
            difficulty = "Medium",
            estimatedMinutes = 30,
            sections = listOf(
                ChapterSection(
                    heading = BiText("পরাগায়ন ও নিষেক", "Pollination & Fertilization"),
                    body = BiText(
                        "পরাগধানী থেকে পরাগরেণু গর্ভমুণ্ডে স্থানান্তরিত হওয়াই পরাগায়ন। পুংগ্যামেট ও ডিম্বাণুর মিলন হলো নিষেক, যা থেকে জাইগোট তৈরি হয়।",
                        "Pollination transfers pollen from anther to stigma. Fertilization fuses male and female gametes to form a diploid zygote."
                    ),
                    examTip = BiText("নিষেকের পর ডিম্বাশয় ফলে এবং ডিম্বক বীজে পরিণত হয়।", "Ovary -> Fruit; Ovule -> Seed.")
                )
            ),
            keyTerms = listOf(
                BiText("জাইগোট", "Zygote") to BiText("নিষেকের ফলে সৃষ্ট প্রথম ডিপ্লয়েড কোষ।", "First diploid cell formed by gamete fusion.")
            )
        ),
        BioChapter(
            id = 12,
            numberLabel = BiText("অধ্যায় ১২", "Ch 12"),
            title = BiText("জীবের বংশগতি ও বিবর্তন", "Heredity & Evolution"),
            summary = BiText(
                "ক্রোমোজোম, DNA ডাবল হেলিক্স, মেন্ডেলের সূত্র, লিঙ্গ নির্ধারণ ও ডারউইনবাদ।",
                "Chromosomes, DNA double helix, Mendel's laws, sex determination, and Darwinism."
            ),
            difficulty = "Hard",
            estimatedMinutes = 40,
            sections = listOf(
                ChapterSection(
                    heading = BiText("DNA ডাবল হেলিক্স", "DNA Double Helix"),
                    body = BiText(
                        "ওয়াটসন ও ক্রিক ১৯৫৩ সালে DNA-এর ডাবল হেলিক্স মডেল দেন। এতে অ্যাডেনিন (A) থাইমিনের (T) সাথে দুটি এবং গুয়ানিন (G) সাইটোসিনের (C) সাথে তিনটি হাইড্রোজেন বন্ড দ্বারা যুক্ত থাকে।",
                        "Watson & Crick proposed the DNA double helix (1953). Base pairing rule: A=T (2 H-bonds), G≡C (3 H-bonds)."
                    ),
                    examTip = BiText("DNA-তে ডিঅক্সিরাইবোজ শর্করা এবং RNA-তে ইউরাসিল থাকে।", "RNA replaces Thymine (T) with Uracil (U).")
                )
            ),
            keyTerms = listOf(
                BiText("DNA", "DNA") to BiText("বংশগতির রাসায়নিক ভিত্তি ও দ্বিসূত্রক নিউক্লিক অ্যাসিড।", "Double-stranded molecule carrying genetic instructions across generations.")
            )
        ),
        BioChapter(
            id = 13,
            numberLabel = BiText("অধ্যায় ১৩", "Ch 13"),
            title = BiText("জীবের পরিবেশ", "Environment of Life"),
            summary = BiText(
                "বাস্তুতন্ত্র, খাদ্যশৃঙ্খল, খাদ্যজাল, শক্তির পিরামিড ও জীববৈচিত্র্য সংরক্ষণ।",
                "Ecosystems, food chains, food webs, trophic pyramids, and biodiversity conservation."
            ),
            difficulty = "Easy",
            estimatedMinutes = 20,
            sections = listOf(
                ChapterSection(
                    heading = BiText("খাদ্যশৃঙ্খল ও ১০% নিয়ম", "Food Chain & 10% Law"),
                    body = BiText(
                        "এক পুষ্টিস্তর থেকে পরের পুষ্টিস্তরে কেবল প্রায় ১০% শক্তি স্থানান্তরিত হয়। উৎপাদক থেকে শুরু করে বিয়োজকে শক্তিপ্রবাহ শেষ হয়।",
                        "Only ~10% of energy transfers between trophic levels; producers form the base of ecological pyramids."
                    ),
                    examTip = BiText("উৎপাদক -> প্রথম শ্রেণির খাদক -> দ্বিতীয় -> সর্বোচ্চ খাদক ক্রম মনে রাখো।", "Producers capture solar energy first.")
                )
            ),
            keyTerms = listOf(
                BiText("বাস্তুতন্ত্র", "Ecosystem") to BiText("জীব ও জড় পরিবেশের পারস্পরিক ক্রিয়ায় গঠিত ব্যবস্থা।", "Functional community of biotic organisms interacting with abiotic factors.")
            )
        ),
        BioChapter(
            id = 14,
            numberLabel = BiText("অধ্যায় ১৪", "Ch 14"),
            title = BiText("জীবপ্রযুক্তি", "Biotechnology"),
            summary = BiText(
                "টিস্যু কালচার, জেনেটিক ইঞ্জিনিয়ারিং, GMO ও ইনসুলিন উৎপাদন।",
                "Tissue culture, genetic engineering, GMOs, and recombinant insulin."
            ),
            difficulty = "Medium",
            estimatedMinutes = 25,
            sections = listOf(
                ChapterSection(
                    heading = BiText("টিস্যু কালচার ও রিকম্বিনেন্ট DNA", "Tissue Culture & Recombinant DNA"),
                    body = BiText(
                        "এক্সপ্ল্যান্ট থেকে জীবাণুমুক্ত মিডিয়ামে অসংখ্য রোগমুক্ত চারা তৈরিই টিস্যু কালচার। প্লাজমিড ও রেস্ট্রিকশন এনজাইম দিয়ে ইনসুলিন জিন ব্যাকটেরিয়ায় প্রবেশ করানো হয়।",
                        "Tissue culture regenerates disease-free plants from explants. Recombinant DNA uses restriction enzymes and plasmids to manufacture human insulin."
                    ),
                    examTip = BiText("রেস্ট্রিকশন এনজাইমকে ‘আণবিক কাঁচি’ (Molecular Scissors) বলা হয়।", "Restriction enzymes are known as molecular scissors.")
                )
            ),
            keyTerms = listOf(
                BiText("প্লাজমিড", "Plasmid") to BiText("ব্যাকটেরিয়ার ক্রোমোজোমের বাইরে থাকা বৃত্তাকার DNA।", "Circular extrachromosomal DNA vector used in genetic engineering.")
            )
        )
    )
}
