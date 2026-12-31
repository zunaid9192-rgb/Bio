package com.example.data

object BioSeedQuestions {
    private fun q(
        id: String, ch: Int, qBn: String, qEn: String,
        o1b: String, o1e: String, o2b: String, o2e: String,
        o3b: String, o3e: String, o4b: String, o4e: String,
        ans: Int, expBn: String, expEn: String
    ) = McqQuestion(
        id = id,
        chapterId = ch,
        question = BiText(qBn, qEn),
        options = listOf(BiText(o1b, o1e), BiText(o2b, o2e), BiText(o3b, o3e), BiText(o4b, o4e)),
        correctIndex = ans,
        explanation = BiText(expBn, expEn)
    )

    val mcqs: List<McqQuestion> = listOf(
        // Ch 1
        q("q1", 1, "দ্বিপদ নামকরণের জনক কে?", "Who proposed binomial nomenclature?", "অ্যারিস্টটল", "Aristotle", "ক্যারোলাস লিনিয়াস", "Carolus Linnaeus", "ডারউইন", "Darwin", "মেন্ডেল", "Mendel", 1, "ক্যারোলাস লিনিয়াস ১৭৫৩ সালে দ্বিপদ নামকরণ প্রবর্তন করেন।", "Carolus Linnaeus introduced binomial nomenclature."),
        q("q2", 1, "ধানের বৈজ্ঞানিক নাম কোনটি?", "Scientific name of rice?", "Oryza sativa", "Oryza sativa", "Homo sapiens", "Homo sapiens", "Artocarpus heterophyllus", "Artocarpus heterophyllus", "Mangifera indica", "Mangifera indica", 0, "ধানের বৈজ্ঞানিক নাম Oryza sativa।", "Oryza sativa is the scientific name of rice."),
        q("q3", 1, "কোন রাজ্যের জীবের কোষপ্রাচীর কাইটিন নির্মিত?", "Which kingdom has chitin cell walls?", "প্লান্টি", "Plantae", "প্রোটিস্টা", "Protista", "ফানজাই", "Fungi", "মনেরা", "Monera", 2, "ছত্রাক বা ফানজাই-এর কোষপ্রাচীর কাইটিন দ্বারা গঠিত।", "Fungi have cell walls made of chitin."),
        q("q4", 1, "কোনটি প্রোক্যারিওটিক রাজ্য?", "Which is a prokaryotic kingdom?", "মনেরা", "Monera", "ফানজাই", "Fungi", "প্লান্টি", "Plantae", "অ্যানিমেলিয়া", "Animalia", 0, "মনেরা রাজ্যের জীবদের সুগঠিত নিউক্লিয়াস নেই।", "Monera lacks a true membrane-bound nucleus."),
        // Ch 2
        q("q5", 2, "কোষের শক্তিঘর বলা হয় কাকে?", "Powerhouse of the cell?", "রাইবোজোম", "Ribosome", "মাইটোকন্ড্রিয়া", "Mitochondria", "গলগি বস্তু", "Golgi body", "লাইসোজোম", "Lysosome", 1, "ATP উৎপন্ন হয় বলে মাইটোকন্ড্রিয়াকে শক্তিঘর বলে।", "Mitochondria produce ATP via cellular respiration."),
        q("q6", 2, "উদ্ভিদকোষের কোষপ্রাচীর কী দিয়ে তৈরি?", "Plant cell walls are made of?", "সেলুলোজ", "Cellulose", "কাইটিন", "Chitin", "লিপিড", "Lipid", "প্রোটিন", "Protein", 0, "সেলুলোজ উদ্ভিদ কোষপ্রাচীরের প্রধান উপাদান।", "Cellulose gives rigidity to plant cell walls."),
        q("q7", 2, "প্রোটিন সংশ্লেষণ করে কোন অঙ্গাণু?", "Which organelle synthesizes proteins?", "ভ্যাকুওল", "Vacuole", "রাইবোজোম", "Ribosome", "সেন্ট্রোসোম", "Centrosome", "প্লাস্টিড", "Plastid", 1, "রাইবোজোম কোষে প্রোটিন তৈরি করে।", "Ribosomes translate mRNA into proteins."),
        q("q8", 2, "মাইটোকন্ড্রিয়ার ভেতরের ভাঁজকে কী বলে?", "Inner membrane folds of mitochondria?", "গ্রানা", "Grana", "স্ট্রোমা", "Stroma", "ক্রিস্টি", "Cristae", "সিস্টারনি", "Cisternae", 2, "ভেতরের পর্দার ভাঁজ হলো ক্রিস্টি।", "Inner folds are called cristae."),
        q("q9", 2, "প্লাস্টিড কোন কোষে অনুপস্থিত?", "Plastids are absent in?", "পাতার কোষ", "Leaf cell", "মূল কোষ", "Root cell", "প্রাণিকোষ", "Animal cell", "শৈবাল", "Algae", 2, "প্রাণিকোষে প্লাস্টিড থাকে না।", "Animal cells do not possess plastids."),
        // Ch 3
        q("q10", 3, "দেহকোষে কোন বিভাজন ঘটে?", "Which division occurs in somatic cells?", "মাইটোসিস", "Mitosis", "মিয়োসিস", "Meiosis", "দ্বিবিভাজন", "Binary fission", "স্পোর", "Sporulation", 0, "মাইটোসিস দেহকোষের বৃদ্ধি ঘটায়।", "Mitosis produces identical somatic cells."),
        q("q11", 3, "কোন ধাপে ক্রোমোজোম বিষুবীয় অঞ্চলে আসে?", "Chromosomes align at the equator in?", "প্রোফেজ", "Prophase", "মেটাফেজ", "Metaphase", "অ্যানাফেজ", "Anaphase", "টেলোফেজ", "Telophase", 1, "মেটাফেজে ক্রোমোজোম সবচেয়ে স্পষ্ট থাকে।", "Alignment occurs during Metaphase."),
        q("q12", 3, "মিয়োসিসে ১টি কোষ থেকে কয়টি কোষ তৈরি হয়?", "How many daughter cells form in meiosis?", "২টি", "2", "৩টি", "3", "৪টি", "4", "৮টি", "8", 2, "মিয়োসিসে ৪টি হ্যাপ্লয়েড কোষ তৈরি হয়।", "Meiosis produces 4 haploid gametes."),
        q("q13", 3, "ক্রসিং ওভার কোথায় ঘটে?", "Where does crossing over happen?", "মাইটোসিস", "Mitosis", "মিয়োসিস-১", "Meiosis I", "অ্যামাইটোসিস", "Amitosis", "টেলোফেজ", "Telophase", 1, "মিয়োসিস-১ এর প্রোফেজ-১ এ ক্রসিং ওভার ঘটে।", "Crossing over occurs in Prophase I."),
        // Ch 4
        q("q14", 4, "সালোকসংশ্লেষণের আলোক পর্যায় কোথায় ঘটে?", "Light reaction occurs in?", "স্ট্রোমা", "Stroma", "গ্রানা", "Grana", "ক্রিস্টি", "Cristae", "নিউক্লিয়াস", "Nucleus", 1, "ক্লোরোপ্লাস্টের গ্রানায় আলোক পর্যায় ঘটে।", "Grana house thylakoids for light reactions."),
        q("q15", 4, "সবাত শ্বসনে ১ অণু গ্লুকোজ থেকে কত ATP হয়?", "ATP from 1 glucose in aerobic respiration?", "২টি", "2", "১৮টি", "18", "৩৮টি", "38", "৪৮টি", "48", 2, "সম্পূর্ণ জারণে ৩৮টি ATP উৎপন্ন হয়।", "Aerobic respiration yields 38 ATP."),
        q("q16", 4, "কোন আলোতে সালোকসংশ্লেষণ সর্বাধিক?", "Maximum photosynthesis wavelength?", "সবুজ", "Green", "লাল ও নীল", "Red & Blue", "হলুদ", "Yellow", "বেগুনি", "Violet only", 1, "ক্লোরোফিল লাল ও নীল আলো সবচেয়ে বেশি শোষণ করে।", "Chlorophyll absorbs red and blue light best."),
        q("q17", 4, "সালোকসংশ্লেষণে নির্গত অক্সিজেনের উৎস কী?", "Source of O2 released in photosynthesis?", "CO2", "CO2", "H2O", "H2O", "গ্লুকোজ", "Glucose", "ক্লোরোফিল", "Chlorophyll", 1, "পানির ফটোলাইসিস থেকে O2 তৈরি হয়।", "Photolysis of water produces O2."),
        q("q18", 4, "গ্লাইকোলাইসিস কোথায় ঘটে?", "Where does glycolysis occur?", "মাইটোকন্ড্রিয়া", "Mitochondria", "সাইটোপ্লাজম", "Cytoplasm", "গ্রানা", "Grana", "নিউক্লিওলাস", "Nucleolus", 1, "গ্লাইকোলাইসিস সাইটোপ্লাজমে ঘটে।", "Glycolysis takes place in the cytoplasm."),
        // Ch 5
        q("q19", 5, "সুস্থ প্রাপ্তবয়স্কের আদর্শ BMI সীমা কোনটি?", "Normal healthy BMI range?", "১০–১৫", "10–15", "১৮.৫–২৪.৯", "18.5–24.9", "২৫–৩০", "25–30", "৩০–৩৫", "30–35", 1, "১৮.৫ থেকে ২৪.৯ হলো আদর্শ BMI।", "18.5 to 24.9 is considered healthy."),
        q("q20", 5, "পাকস্থলীতে প্রোটিন পরিপাককারী এনজাইম কোনটি?", "Protein enzyme in the stomach?", "টায়ালিন", "Ptyalin", "পেপসিন", "Pepsin", "লাইপেজ", "Lipase", "মল্টেজ", "Maltase", 1, "পেপসিন অম্লীয় পরিবেশে আমিষ পরিপাক করে।", "Pepsin digests proteins in acidic stomach juice."),
        q("q21", 5, "মুখগহ্বরে শর্করা পরিপাকে সাহায্য করে?", "Enzyme digesting starch in mouth?", "টায়ালিন", "Ptyalin", "পেপসিন", "Pepsin", "ট্রিপসিন", "Trypsin", "রেনিন", "Rennin", 0, "লালার টায়ালিন শ্বেতসারকে মল্টোজে ভাঙে।", "Salivary ptyalin breaks starch to maltose."),
        q("q22", 5, "পিত্তরস তৈরি হয় কোথায়?", "Where is bile produced?", "অগ্ন্যাশয়", "Pancreas", "যকৃৎ", "Liver", "পাকস্থলী", "Stomach", "ক্ষুদ্রান্ত্র", "Small intestine", 1, "যকৃতে পিত্তরস তৈরি হয় এবং পিত্তথলিতে জমা থাকে।", "Bile is produced by the liver."),
        // Ch 6
        q("q23", 6, "মানব হৃৎপিণ্ডে কয়টি প্রকোষ্ঠ?", "Chambers in human heart?", "২টি", "2", "৩টি", "3", "৪টি", "4", "৫টি", "5", 2, "দুটি অলিন্দ ও দুটি নিলয় মিলে ৪টি প্রকোষ্ঠ।", "Two atria and two ventricles."),
        q("q24", 6, "সার্বজনীন দাতা রক্তের গ্রুপ কোনটি?", "Universal donor blood group?", "A+", "A+", "B+", "B+", "AB+", "AB+", "O−", "O−", 3, "O− রক্তে কোনো A, B বা Rh অ্যান্টিজেন থাকে না।", "O− lacks A, B, and Rh antigens."),
        q("q25", 6, "কোন ধমনি CO2 যুক্ত রক্ত বহন করে?", "Which artery carries deoxygenated blood?", "মহাধমনি", "Aorta", "পালমোনারি ধমনি", "Pulmonary artery", "করোনারি", "Coronary", "রেনাল", "Renal", 1, "পালমোনারি ধমনি ফুসফুসে CO2 যুক্ত রক্ত নেয়।", "Pulmonary artery carries CO2-rich blood to lungs."),
        q("q26", 6, "অভিস্রবণে পানির গতি কোন দিকে?", "Osmosis moves water toward?", "বেশি পানির দিকে", "Lower solute", "বেশি ঘন দ্রবণের দিকে", "Higher solute", "উভয় দিকে সমান", "No net flow", "উপরে", "Upward only", 1, "কম ঘনত্ব থেকে বেশি ঘনত্বের দ্রবণে দ্রাবক যায়।", "Water moves toward hypertonic (higher solute) side."),
        q("q27", 6, "সার্বজনীন গ্রহীতা রক্তের গ্রুপ কোনটি?", "Universal recipient blood group?", "O+", "O+", "AB+", "AB+", "A−", "A−", "B−", "B−", 1, "AB+ রক্তে কোনো অ্যান্টিবডি থাকে না।", "AB+ plasma lacks anti-A, anti-B, and anti-Rh antibodies."),
        // Ch 7
        q("q28", 7, "ফুসফুসের কার্যকরী একক কোনটি?", "Functional unit of lungs?", "নেফ্রন", "Nephron", "অ্যালভিওলাস", "Alveolus", "নিউরন", "Neuron", "ভিলি", "Villi", 1, "অ্যালভিওলাসে গ্যাস বিনিময় ঘটে।", "Gas exchange happens in alveoli."),
        q("q29", 7, "পত্ররন্ধ্র খোলা ও বন্ধ নিয়ন্ত্রণ করে কে?", "What controls stomata opening?", "রক্ষীকোষ", "Guard cells", "জাইলেম", "Xylem", "ফ্লোয়েম", "Phloem", "কিউটিকল", "Cuticle", 0, "রক্ষীকোষের স্ফীতি ও শিথিলতা পত্ররন্ধ্র নিয়ন্ত্রণ করে।", "Turgor changes in guard cells open/close stomata."),
        q("q30", 7, "রক্তে O2 পরিবহন করে কোনটি?", "What carries oxygen in blood?", "প্লাজমা", "Plasma", "হিমোগ্লোবিন", "Hemoglobin", "অণুচক্রিকা", "Platelets", "WBC", "WBC", 1, "লোহিত কণিকার হিমোগ্লোবিন অক্সিজেন বহন করে।", "Hemoglobin binds O2 to form oxyhemoglobin."),
        // Ch 8
        q("q31", 8, "বৃক্কের গঠন ও কাজের একক কী?", "Unit of kidney?", "নিউরন", "Neuron", "নেফ্রন", "Nephron", "অ্যালভিওলাস", "Alveolus", "অ্যাক্সন", "Axon", 1, "প্রতিটি বৃক্কে ~১০-১২ লক্ষ নেফ্রন থাকে।", "Each kidney holds ~1 million nephrons."),
        q("q32", 8, "ম্যালপিজিয়ান অঙ্গ কোন দুটি নিয়ে গঠিত?", "Malpighian body consists of?", "গ্লোমেরুলাস ও বোম্যান্স ক্যাপসুল", "Glomerulus & Bowman's capsule", "হেনলির লুপ", "Loop of Henle", "সংগ্রাহী নালী", "Collecting duct", "ইউরেটার", "Ureter", 0, "রক্ত ছাঁকার কাজটি ম্যালপিজিয়ান অঙ্গে ঘটে।", "Ultrafiltration happens here."),
        q("q33", 8, "মানবদেহের মূত্রের রং হালকা হলুদ কেন?", "Yellow color of urine is due to?", "হিমোগ্লোবিন", "Hemoglobin", "ইউরোক্রোম", "Urochrome", "বিলিরুবিন", "Bilirubin", "ইনসুলিন", "Insulin", 1, "ইউরোক্রোম রঞ্জকের কারণে মূত্র হলুদ দেখায়।", "Urochrome pigment tints urine yellow."),
        q("q34", 8, "বৃক্ক বিকল হলে কোন চিকিৎসায় রক্ত পরিশোধন হয়?", "Treatment filtering blood in kidney failure?", "বায়োপসি", "Biopsy", "ডায়ালাইসিস", "Dialysis", "ECG", "ECG", "MRI", "MRI", 1, "ডায়ালাইসিস কৃত্রিম বৃক্কের মতো কাজ করে।", "Dialysis removes wastes externally."),
        // Ch 9
        q("q35", 9, "পূর্ণবয়স্ক মানুষের দেহে কতটি অস্থি থাকে?", "Total bones in adult human body?", "১৯৬", "196", "২০৬", "206", "২১৬", "216", "২৫০", "250", 1, "পূর্ণবয়স্ক মানদেহে ২০৬টি অস্থি।", "Adults have 206 bones."),
        q("q36", 9, "পেশিকে অস্থির সাথে যুক্ত করে কে?", "Attaches muscle to bone?", "লিগামেন্ট", "Ligament", "টেন্ডন", "Tendon", "তরুণাস্থি", "Cartilage", "ফ্লুইড", "Fluid", 1, "টেন্ডন পেশি-হাড় সংযোগ দেয়।", "Tendons attach muscle to bone."),
        q("q37", 9, "হাড়কে হাড়ের সাথে যুক্ত করে কোনটি?", "Attaches bone to bone?", "টেন্ডন", "Tendon", "লিগামেন্ট", "Ligament", "পেশি", "Muscle", "স্নায়ু", "Nerve", 1, "লিগামেন্ট হাড়-হাড় বন্ধনী।", "Ligaments stabilize joints bone-to-bone."),
        q("q38", 9, "দেহের দীর্ঘতম অস্থি কোনটি?", "Longest bone in human body?", "হিউমেরাস", "Humerus", "ফিমার", "Femur", "টিবিয়া", "Tibia", "রেডিয়াস", "Radius", 1, "উরুর হাড় ফিমার সবচেয়ে দীর্ঘ।", "The femur (thigh bone) is longest."),
        // Ch 10
        q("q39", 10, "স্নায়ুতন্ত্রের গঠন ও কাজের একক কোনটি?", "Unit of nervous system?", "নেফ্রন", "Nephron", "নিউরন", "Neuron", "মস্তিষ্ক", "Brain", "সুষুম্নাকাণ্ড", "Spinal cord", 1, "নিউরন স্নায়বিক সংকেত পরিবহন করে।", "Neurons transmit nerve impulses."),
        q("q40", 10, "দুটি নিউরনের সংযোগস্থলকে কী বলে?", "Junction between two neurons?", "অ্যাক্সন", "Axon", "সিন্যাপস", "Synapse", "ডেনড্রাইট", "Dendrite", "মায়োলিন", "Myelin", 1, "সিন্যাপসে নিউরোট্রান্সমিটার দিয়ে সংকেত যায়।", "Synapse bridges signal transfer."),
        q("q41", 10, "ইনসুলিন নিঃসৃত হয় কোন গ্রন্থি থেকে?", "Which gland secretes insulin?", "পিটুইটারি", "Pituitary", "থাইরয়েড", "Thyroid", "অগ্ন্যাশয়", "Pancreas", "অ্যাড্রেনাল", "Adrenal", 2, "অগ্ন্যাশয়ের আইলেটস অব ল্যাঙ্গারহ্যান্স ইনসুলিন তৈরি করে।", "Pancreas secretes insulin."),
        q("q42", 10, "কোনটি উদ্ভিদ হরমোন?", "Which is a plant hormone?", "ইনসুলিন", "Insulin", "অক্সিন", "Auxin", "অ্যাড্রেনালিন", "Adrenaline", "থাইরক্সিন", "Thyroxine", 1, "অক্সিন উদ্ভিদের বৃদ্ধিতে সাহায্য করে।", "Auxin promotes plant cell elongation."),
        // Ch 11
        q("q43", 11, "নিষেকের পর ডিম্বাশয় কীসে পরিণত হয়?", "After fertilization ovary becomes?", "বীজ", "Seed", "ফল", "Fruit", "ভ্রূণ", "Embryo", "মূল", "Root", 1, "ডিম্বাশয় ফলে এবং ডিম্বক বীজে রূপান্তরিত হয়।", "Ovary develops into fruit; ovule into seed."),
        q("q44", 11, "মানুষের জাইগোটে ক্রোমোজোম সংখ্যা কত?", "Chromosomes in human zygote?", "২৩", "23", "৪৪", "44", "৪৬", "46", "৪৮", "48", 2, "২৩+২৩ = ৪৬টি (২৩ জোড়া)।", "Diploid zygote has 46 chromosomes."),
        q("q45", 11, "পতঙ্গপরাগী ফুলের বৈশিষ্ট্য কোনটি?", "Feature of insect-pollinated flowers?", "বর্ণহীন", "Colorless", "রঙিন ও মধুগ্রন্থিযুক্ত", "Colorful & nectar-rich", "অতি হালকা পরাগ", "Ultra-light pollen", "গন্ধহীন", "Scentless", 1, "কীটপতঙ্গ আকর্ষণ করতে রঙিন পাপড়ি ও মধু থাকে।", "Bright petals and nectar attract insects."),
        // Ch 12
        q("q46", 12, "DNA ডাবল হেলিক্স মডেল কে দেন?", "Who proposed DNA double helix?", "মেন্ডেল", "Mendel", "ওয়াটসন ও ক্রিক", "Watson & Crick", "লিনিয়াস", "Linnaeus", "ফ্লেমিং", "Fleming", 1, "১৯৫৩ সালে ওয়াটসন ও ক্রিক মডেলটি প্রকাশ করেন।", "Watson & Crick described the double helix in 1953."),
        q("q47", 12, "DNA-তে অ্যাডেনিন কার সাথে যুক্ত হয়?", "Adenine pairs with which base in DNA?", "গুয়ানিন", "Guanine", "সাইটোসিন", "Cytosine", "থাইমিন", "Thymine", "ইউরাসিল", "Uracil", 2, "A=T (২টি হাইড্রোজেন বন্ড)।", "Adenine pairs with Thymine."),
        q("q48", 12, "RNA-তে থাইমিনের বদলে কী থাকে?", "In RNA, Thymine is replaced by?", "অ্যাডেনিন", "Adenine", "ইউরাসিল", "Uracil", "গুয়ানিন", "Guanine", "সাইটোসিন", "Cytosine", 1, "RNA-তে ইউরাসিল (U) থাকে।", "RNA contains Uracil instead of Thymine."),
        q("q49", 12, "বংশগতিবিদ্যার জনক কে?", "Father of genetics?", "ডারউইন", "Darwin", "গ্রেগর জোহান মেন্ডেল", "Gregor Mendel", "পাস্তুর", "Pasteur", "হুক", "Hooke", 1, "মটরশুঁটি নিয়ে পরীক্ষার মাধ্যমে মেন্ডেল সূত্র আবিষ্কার করেন।", "Gregor Mendel established the laws of inheritance."),
        q("q50", 12, "মানুষের লিঙ্গ নির্ধারণকারী ক্রোমোজোম কোনটি?", "Sex chromosomes in human males?", "XX", "XX", "XY", "XY", "YY", "YY", "XO", "XO", 1, "পুরুষের ক্ষেত্রে XY এবং নারীর XX।", "Males carry XY sex chromosomes."),
        // Ch 13
        q("q51", 13, "এক পুষ্টিস্তর থেকে পরের স্তরে কত শক্তি যায়?", "Energy transferred per trophic level?", "১%", "1%", "১০%", "10%", "৫০%", "50%", "৯০%", "90%", 1, "লিন্ডেম্যানের ১০% নিয়ম অনুযায়ী ~১০% শক্তি স্থানান্তরিত হয়।", "Only about 10% moves to the next trophic level."),
        q("q52", 13, "বাস্তুতন্ত্রে উৎপাদক কারা?", "Who are producers in an ecosystem?", "হরিণ", "Deer", "সবুজ উদ্ভিদ", "Green plants", "বাঘ", "Tiger", "ছত্রাক", "Fungi", 1, "সবুজ উদ্ভিদ সূর্যালোক থেকে খাদ্য উৎপাদন করে।", "Green plants convert solar energy into food."),
        q("q53", 13, "মৃত জীবদেহ বিয়োজন করে কারা?", "Who decomposes dead organisms?", "ব্যাকটেরিয়া ও ছত্রাক", "Bacteria & Fungi", "তৃণভোজী", "Herbivores", "পাখি", "Birds", "মাছ", "Fish", 0, "বিয়োজকেরা পুষ্টি উপাদান মাটিতে ফিরিয়ে দেয়।", "Decomposers recycle nutrients."),
        // Ch 14
        q("q54", 14, "কোন এনজাইমকে ‘আণবিক কাঁচি’ বলে?", "Which enzyme is called molecular scissors?", "পেপসিন", "Pepsin", "রেস্ট্রিকশন এনজাইম", "Restriction enzyme", "লাইপেজ", "Lipase", "অ্যামাইলেজ", "Amylase", 1, "রেস্ট্রিকশন এনজাইম নির্দিষ্ট স্থানে DNA কাটে।", "Restriction enzymes cleave DNA at specific sites."),
        q("q55", 14, "টিস্যু কালচারে ব্যবহৃত উদ্ভিদ অংশকে কী বলে?", "Plant tissue used in tissue culture?", "এক্সপ্ল্যান্ট", "Explant", "ক্যালাস", "Callus", "প্লাজমিড", "Plasmid", "জাইগোট", "Zygote", 0, "মূল উদ্ভিদ থেকে নেওয়া অংশই এক্সপ্ল্যান্ট।", "Explant is the excised tissue placed in sterile culture."),
        q("q56", 14, "রিকম্বিনেন্ট DNA প্রযুক্তিতে বাহক হিসেবে কী ব্যবহৃত হয়?", "Common vector in recombinant DNA?", "প্লাজমিড", "Plasmid", "রাইবোজোম", "Ribosome", "গলগি বস্তু", "Golgi body", "লাইসোজোম", "Lysosome", 0, "ব্যাকটেরিয়ার বৃত্তাকার প্লাজমিড বাহক হিসেবে ব্যবহৃত হয়।", "Bacterial plasmids serve as DNA vectors.")
    )
}
