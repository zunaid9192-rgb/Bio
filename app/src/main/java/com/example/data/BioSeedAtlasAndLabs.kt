package com.example.data

object BioSeedAtlasAndLabs {
    val models3D: List<AnatomyModel3D> = listOf(
        AnatomyModel3D(
            id = "plant_cell",
            title = BiText("উদ্ভিদ কোষ", "Plant Cell"),
            subtitle = BiText("কোষপ্রাচীর, ক্লোরোপ্লাস্ট ও বৃহৎ গহ্বর", "Cell wall, chloroplast & central vacuole"),
            chapterId = 2,
            parts = listOf(
                AnatomyPart("pc_wall", BiText("কোষপ্রাচীর", "Cell Wall"), BiText("সেলুলোজ নির্মিত দৃঢ় বাইরের আবরণ।", "Rigid cellulose outer layer providing structure."), BiText("প্রাণিকোষে অনুপস্থিত।", "Absent in animal cells."), 0xFF00E5A0, 0, 0f, 0f, 0f, 1.0f),
                AnatomyPart("pc_vac", BiText("কোষগহ্বর", "Central Vacuole"), BiText("পানি ও খনিজ জমা রাখে এবং স্ফীতি বজায় রাখে।", "Stores cell sap and maintains turgor pressure."), BiText("উদ্ভিদকোষে খুব বড় হয়।", "Occupies up to 80% volume in mature cells."), 0xFF00D4FF, 1, -0.22f, 0.08f, 0.1f, 0.42f),
                AnatomyPart("pc_nuc", BiText("নিউক্লিয়াস", "Nucleus"), BiText("কোষের নিয়ন্ত্রণকেন্দ্র ও DNA ধারক।", "Control center storing DNA chromosomes."), BiText("কেন্দ্রের একপাশে সরে থাকে।", "Often pushed toward edge by vacuole."), 0xFFA78BFA, 2, 0.34f, -0.18f, 0.22f, 0.25f),
                AnatomyPart("pc_chl", BiText("ক্লোরোপ্লাস্ট", "Chloroplast"), BiText("সালোকসংশ্লেষণের মাধ্যমে খাদ্য তৈরি করে।", "Runs photosynthesis inside grana & stroma."), BiText("সবুজ রঙের প্লাস্টিড।", "Contains chlorophyll pigment."), 0xFF22C55E, 2, 0.25f, 0.36f, -0.15f, 0.19f),
                AnatomyPart("pc_mit", BiText("মাইটোকন্ড্রিয়া", "Mitochondria"), BiText("ATP শক্তি উৎপন্ন করে।", "Generates ATP energy."), BiText("কোষের শক্তিঘর।", "Powerhouse of the cell."), 0xFFFFB84D, 3, -0.35f, -0.32f, 0.25f, 0.16f)
            )
        ),
        AnatomyModel3D(
            id = "animal_cell",
            title = BiText("প্রাণিকোষ", "Animal Cell"),
            subtitle = BiText("ঝিল্লি, নিউক্লিয়াস ও সেন্ট্রোসোম", "Membrane, nucleus & centrosome"),
            chapterId = 2,
            parts = listOf(
                AnatomyPart("ac_mem", BiText("কোষঝিল্লি", "Plasma Membrane"), BiText("অর্ধভেদ্য লিপিড দ্বিস্তর আবরণ।", "Selectively permeable phospholipid bilayer."), BiText("উপাদান চলাচল নিয়ন্ত্রণ করে।", "Controls transport into/out of cell."), 0xFF00D4FF, 0, 0f, 0f, 0f, 0.92f),
                AnatomyPart("ac_nuc", BiText("নিউক্লিয়াস", "Nucleus"), BiText("কেন্দ্রীয় নিয়ন্ত্রণকেন্দ্র।", "Central genetic command center."), BiText("ক্রোমোজোম ও নিউক্লিওলাস থাকে।", "Contains nucleolus & chromatin."), 0xFFA78BFA, 1, 0f, 0f, 0.12f, 0.32f),
                AnatomyPart("ac_mit", BiText("মাইটোকন্ড্রিয়া", "Mitochondria"), BiText("সবাত শ্বসনে ATP তৈরি।", "Produces ATP via respiration."), BiText("দ্বিস্তর ঝিল্লি ও ক্রিস্টি।", "Inner folds form cristae."), 0xFFFFB84D, 2, 0.42f, -0.22f, 0.2f, 0.17f),
                AnatomyPart("ac_gol", BiText("গলগি বস্তু", "Golgi Apparatus"), BiText("প্রোটিন প্যাকেজিং ও নিঃসরণ।", "Modifies and packages proteins."), BiText("সিস্টারনি নিয়ে গঠিত।", "Stacked membrane sacs."), 0xFFFF5E7E, 2, -0.38f, 0.26f, -0.15f, 0.20f),
                AnatomyPart("ac_cen", BiText("সেন্ট্রোসোম", "Centrosome"), BiText("কোষ বিভাজনে স্পিন্ডল তন্তু তৈরি।", "Forms spindle fibers in mitosis."), BiText("কেবল প্রাণিকোষে থাকে।", "Key marker of animal cells."), 0xFF00E5A0, 3, -0.3f, -0.35f, 0.32f, 0.13f)
            )
        ),
        AnatomyModel3D(
            id = "mitochondria",
            title = BiText("মাইটোকন্ড্রিয়া", "Mitochondria"),
            subtitle = BiText("ক্রিস্টি, ম্যাট্রিক্স ও ATP সিন্থেজ", "Cristae, matrix & ATP synthase"),
            chapterId = 2,
            parts = listOf(
                AnatomyPart("m_out", BiText("বহিঃঝিল্লি", "Outer Membrane"), BiText("মসৃণ সুরক্ষামূলক আবরণ।", "Smooth protective outer lipid layer."), BiText("অণু চলাচলের ছিদ্রযুক্ত।", "Permeable to small molecules."), 0xFFFFB84D, 0, 0f, 0f, 0f, 0.95f),
                AnatomyPart("m_cri", BiText("ক্রিস্টি", "Cristae"), BiText("ভেতরের পর্দার ভাঁজ, ATP তৈরি বাড়ায়।", "Folds increasing surface area for ATP."), BiText("অক্সিজোম বহন করে।", "Hosts electron transport chain."), 0xFFFF5E7E, 1, -0.22f, 0f, 0.2f, 0.26f),
                AnatomyPart("m_mat", BiText("ম্যাট্রিক্স", "Matrix"), BiText("ক্রেবস চক্রের এনজাইম সমৃদ্ধ তরল।", "Enzyme-rich fluid for Krebs cycle."), BiText("নিজস্ব বৃত্তাকার DNA আছে।", "Contains mitochondrial DNA."), 0xFF00E5A0, 2, 0.24f, 0.12f, -0.1f, 0.22f),
                AnatomyPart("m_oxy", BiText("অক্সিজোম (F1)", "Oxysome"), BiText("ATP সংশ্লেষণ কণা।", "ATP synthase catalytic heads."), BiText("বৃত্তাকার কণা।", "Converts ADP -> ATP."), 0xFF00D4FF, 3, 0.08f, -0.25f, 0.3f, 0.14f)
            )
        ),
        AnatomyModel3D(
            id = "chloroplast",
            title = BiText("ক্লোরোপ্লাস্ট", "Chloroplast"),
            subtitle = BiText("গ্রানা, থাইলাকয়েড ও স্ট্রোমা", "Grana, thylakoids & stroma"),
            chapterId = 4,
            parts = listOf(
                AnatomyPart("c_env", BiText("দ্বিস্তর আবরণ", "Envelope"), BiText("ক্লোরোপ্লাস্টের বাইরের ঝিল্লি।", "Double membrane outer shell."), BiText("অর্ধভেদ্য।", "Regulates metabolite exchange."), 0xFF00E5A0, 0, 0f, 0f, 0f, 0.95f),
                AnatomyPart("c_gra", BiText("গ্রানা স্তূপ", "Grana Stack"), BiText("আলোক বিক্রিয়া ঘটে এখানে।", "Stacks of thylakoids for light reactions."), BiText("ক্লোরোফিল সমৃদ্ধ।", "Captures red & blue light."), 0xFF22C55E, 1, -0.26f, 0.05f, 0.22f, 0.28f),
                AnatomyPart("c_str", BiText("স্ট্রোমা", "Stroma"), BiText("ক্যালভিন চক্র / অন্ধকার পর্যায়।", "Site of Calvin cycle carbon fixation."), BiText("শর্করা তৈরি হয়।", "Uses ATP & NADPH."), 0xFF00D4FF, 2, 0.25f, -0.08f, -0.15f, 0.24f),
                AnatomyPart("c_lam", BiText("স্ট্রোমা ল্যামেলি", "Lamella"), BiText("গ্রানাগুলোর সংযোগ নালি।", "Connects adjacent grana stacks."), BiText("ইলেকট্রন পরিবহনে সহায়ক।", "Integrates light capture."), 0xFFFFB84D, 3, 0f, 0.18f, 0.28f, 0.13f)
            )
        ),
        AnatomyModel3D(
            id = "dna",
            title = BiText("DNA ডাবল হেলিক্স", "DNA Double Helix"),
            subtitle = BiText("A=T ও G≡C ক্ষারক জোড়", "A=T & G≡C base-pairing"),
            chapterId = 12,
            parts = listOf(
                AnatomyPart("d_back", BiText("সুগার-ফসফেট শৃঙ্খল", "Sugar-Phosphate Backbone"), BiText("ডিঅক্সিরাইবোজ ও ফসফেটের বাইরের সিঁড়ি।", "Structural strands of alternating sugar & phosphate."), BiText("বিপরীতমুখী (5'→3')।", "Antiparallel double strands."), 0xFF00D4FF, 0, -0.3f, 0f, 0f, 0.2f),
                AnatomyPart("d_at", BiText("A = T জোড়", "A = T Base Pair"), BiText("অ্যাডেনিন ও থাইমিনের ২টি হাইড্রোজেন বন্ড।", "Adenine pairs with Thymine via 2 H-bonds."), BiText("RNA-তে T-এর বদলে U।", "Uracil replaces T in RNA."), 0xFF00E5A0, 1, 0f, -0.25f, 0.1f, 0.18f),
                AnatomyPart("d_gc", BiText("G ≡ C জোড়", "G ≡ C Base Pair"), BiText("গুয়ানিন ও সাইটোসিনের ৩টি হাইড্রোজেন বন্ড।", "Guanine pairs with Cytosine via 3 H-bonds."), BiText("অধিক স্থিতিশীল বন্ধন।", "Stronger triple H-bond."), 0xFFFFB84D, 2, 0f, 0.25f, -0.1f, 0.18f)
            )
        ),
        AnatomyModel3D(
            id = "heart",
            title = BiText("মানব হৃৎপিণ্ড", "Human Heart"),
            subtitle = BiText("অ্যানিমেটেড পাম্পিং ৪ প্রকোষ্ঠ", "Animated beating 4 chambers"),
            chapterId = 6,
            parts = listOf(
                AnatomyPart("h_ra", BiText("ডান অলিন্দ", "Right Atrium"), BiText("সারা দেহ থেকে CO2 যুক্ত রক্ত গ্রহণ করে।", "Receives deoxygenated blood from vena cava."), BiText("SA নোড (পেসমেকার) এখানে।", "Houses SA node pacemaker."), 0xFF38BDF8, 1, -0.28f, -0.26f, 0.15f, 0.25f),
                AnatomyPart("h_rv", BiText("ডান নিলয়", "Right Ventricle"), BiText("ফুসফুসে CO2 যুক্ত রক্ত পাম্প করে।", "Pumps blood to lungs via pulmonary artery."), BiText("প্রাচীর বাম নিলয়ের চেয়ে পাতলা।", "Thinner wall than left ventricle."), 0xFF0EA5E9, 2, -0.22f, 0.22f, 0.2f, 0.29f),
                AnatomyPart("h_la", BiText("বাম অলিন্দ", "Left Atrium"), BiText("ফুসফুস থেকে O2 যুক্ত রক্ত গ্রহণ করে।", "Receives oxygenated blood from lungs."), BiText("বাইকাসপিড কপাটিকা থাকে।", "Mitral valve leads to LV."), 0xFFFF5E7E, 1, 0.28f, -0.26f, 0.15f, 0.25f),
                AnatomyPart("h_lv", BiText("বাম নিলয়", "Left Ventricle"), BiText("মহাধমনি দিয়ে সারা দেহে O2 রক্ত পাঠায়।", "Pumps oxygenated blood body-wide via aorta."), BiText("সবচেয়ে পুরু পেশি প্রাচীর।", "Thickest muscular chamber."), 0xFFEF4444, 2, 0.22f, 0.26f, 0.2f, 0.32f),
                AnatomyPart("h_ao", BiText("মহাধমনি (Aorta)", "Aorta"), BiText("দেহের বৃহত্তম ধমনি।", "Largest artery exiting left ventricle."), BiText("উচ্চ চাপে রক্ত পরিবহন।", "Withstands peak systolic pressure."), 0xFFFFB84D, 3, 0.05f, -0.52f, -0.1f, 0.17f)
            )
        ),
        AnatomyModel3D(
            id = "nephron",
            title = BiText("নেফ্রন", "Nephron"),
            subtitle = BiText("গ্লোমেরুলাস, বোম্যান্স ক্যাপসুল ও নালিকা", "Glomerulus, Bowman's capsule & tubules"),
            chapterId = 8,
            parts = listOf(
                AnatomyPart("n_glo", BiText("গ্লোমেরুলাস", "Glomerulus"), BiText("রক্তের ছাঁকনি কৈশিকজালিকা।", "High-pressure capillary tuft filtering plasma."), BiText("ম্যালপিজিয়ান অঙ্গের অংশ।", "Starts ultrafiltration."), 0xFFFF5E7E, 1, -0.35f, -0.35f, 0.15f, 0.22f),
                AnatomyPart("n_bow", BiText("বোম্যান্স ক্যাপসুল", "Bowman's Capsule"), BiText("ছাঁকা তরল সংগ্রহ করে।", "Cup collecting glomerular filtrate."), BiText("গ্লোমেরুলাসকে ঘিরে রাখে।", "Encloses the glomerulus."), 0xFFFFB84D, 2, -0.35f, -0.35f, -0.05f, 0.31f),
                AnatomyPart("n_hen", BiText("হেনলির লুপ", "Loop of Henle"), BiText("পানি ও লবণ পুনঃশোষণ করে।", "Concentrates urine via water/salt reabsorption."), BiText("U আকৃতির নালিকা।", "Hairpin U-shaped loop."), 0xFF00D4FF, 2, 0.05f, 0.36f, 0.1f, 0.23f),
                AnatomyPart("n_cd", BiText("সংগ্রাহী নালী", "Collecting Duct"), BiText("চূড়ান্ত মূত্র রেনাল পেলভিসে পাঠায়।", "Channels urine to renal pelvis."), BiText("ADH হরমোন কাজ করে।", "Target of ADH regulation."), 0xFF00E5A0, 3, 0.42f, 0.05f, -0.1f, 0.19f)
            )
        ),
        AnatomyModel3D(
            id = "neuron",
            title = BiText("নিউরন", "Neuron"),
            subtitle = BiText("কোষদেহ, ডেনড্রাইট ও অ্যাক্সন", "Cell body, dendrites & axon"),
            chapterId = 10,
            parts = listOf(
                AnatomyPart("nr_cb", BiText("কোষদেহ (Soma)", "Cell Body (Soma)"), BiText("নিউক্লিয়াস ও সাইটোপ্লাজম ধারক।", "Integrates signals and houses nucleus."), BiText("নিসল দানা থাকে।", "Contains Nissl bodies."), 0xFFA78BFA, 1, -0.38f, -0.05f, 0.1f, 0.28f),
                AnatomyPart("nr_den", BiText("ডেনড্রাইট", "Dendrites"), BiText("সংকেত গ্রহণ করে কোষদেহে আনে।", "Receives incoming nerve impulses."), BiText("শাখাপ্রশাখাময়।", "Tree-like receptor branches."), 0xFF00D4FF, 2, -0.58f, -0.25f, 0.2f, 0.16f),
                AnatomyPart("nr_ax", BiText("অ্যাক্সন ও মায়োলিন", "Axon & Myelin"), BiText("দ্রুত বৈদ্যুতিক সংকেত পরিবহন।", "Insulated cable speeding impulse travel."), BiText("র‍্যানভিয়ারের পর্ব থাকে।", "Saltatory conduction."), 0xFF00E5A0, 2, 0.08f, 0f, 0.1f, 0.22f),
                AnatomyPart("nr_syn", BiText("অ্যাক্সন টার্মিনাল", "Axon Terminal"), BiText("সিন্যাপসে নিউরোট্রান্সমিটার ছাড়ে।", "Releases neurotransmitters at synapse."), BiText("পরবর্তী নিউরনে সংকেত দেয়।", "Bridges synaptic cleft."), 0xFFFFB84D, 3, 0.48f, 0.08f, 0.15f, 0.18f)
            )
        ),
        AnatomyModel3D(
            id = "skeleton",
            title = BiText("মানব কঙ্কালতন্ত্র", "Human Skeleton"),
            subtitle = BiText("করোটি, মেরুদণ্ড, বক্ষপিঞ্জর ও অঙ্গ", "Skull, spine, ribcage & limbs"),
            chapterId = 9,
            parts = listOf(
                AnatomyPart("sk_sk", BiText("করোটি (Skull)", "Skull"), BiText("মস্তিষ্ক সুরক্ষিত রাখে।", "Protects the brain."), BiText("অচল অস্থিসন্ধি।", "Fused immovable sutures."), 0xFFE2E8F0, 1, 0f, -0.56f, 0.1f, 0.20f),
                AnatomyPart("sk_rib", BiText("বক্ষপিঞ্জর", "Ribcage"), BiText("হৃৎপিণ্ড ও ফুসফুস রক্ষা করে।", "Shields heart and lungs."), BiText("১২ জোড়া পর্শুকা।", "12 pairs of ribs."), 0xFF00D4FF, 2, 0f, -0.18f, 0.15f, 0.26f),
                AnatomyPart("sk_sp", BiText("মেরুদণ্ড", "Vertebral Column"), BiText("দেহের প্রধান অক্ষ ও সুষুম্নাকাণ্ড রক্ষক।", "Central support shielding spinal cord."), BiText("৩৩টি কশেরুকা।", "33 vertebrae in infants."), 0xFF00E5A0, 2, 0f, 0.08f, -0.15f, 0.16f),
                AnatomyPart("sk_fem", BiText("ফিমার (উরুর হাড়)", "Femur"), BiText("দেহের দীর্ঘতম ও শক্তিশালী অস্থি।", "Longest, strongest bone in the body."), BiText("হিপ ও হাঁটু যুক্ত করে।", "Supports full body weight."), 0xFFFFB84D, 3, 0.18f, 0.44f, 0.1f, 0.16f)
            )
        )
    )

    val cqQuestions: List<CqQuestion> = listOf(
        CqQuestion(
            id = "cq1",
            chapterId = 2,
            stem = BiText(
                "রাফি মাইক্রোস্কোপে একটি সবুজ পাতার কোষ ও মানুষের গালের কোষ দেখল। প্রথমটিতে দৃঢ় আবরণ ও সবুজ অঙ্গাণু থাকলেও দ্বিতীয়টিতে তা ছিল না, তবে উভয়েই শক্তি উৎপাদক অঙ্গাণু ছিল।",
                "Rafi observed a green leaf cell and a human cheek cell under a microscope. The first had a rigid outer wall and green organelles absent in the second, though both contained ATP-making organelles."
            ),
            ka = BiText("প্লাস্টিড কী?", "What is a plastid?") to BiText("উদ্ভিদকোষে উপস্থিত বর্ণধারক বা খাদ্য সঞ্চয়কারী ঝিল্লিযুক্ত অঙ্গাণু।", "Membrane-bound pigment/storage organelle found in plant cells."),
            kha = BiText("মাইটোকন্ড্রিয়াকে শক্তিঘর বলা হয় কেন?", "Why is mitochondria called the powerhouse?") to BiText("সবাত শ্বসনের মাধ্যমে গ্লুকোজ ভেঙে ATP তৈরি করে বলে।", "It breaks down glucose aerobically to produce ATP energy."),
            ga = BiText("প্রথম কোষের সবুজ অঙ্গাণুর গঠন বর্ণনা করো।", "Describe the green organelle in the first cell.") to BiText("ক্লোরোপ্লাস্ট দ্বিস্তর ঝিল্লি, স্ট্রোমা ও থাইলাকয়েড স্তূপ (গ্রানা) নিয়ে গঠিত।", "Chloroplast consists of a double membrane, stroma fluid, and stacked grana."),
            gha = BiText("উদ্ভিদ ও প্রাণিকোষের পার্থক্য জীবজগতে কী ভূমিকা রাখে? বিশ্লেষণ করো।", "Analyze how differences between both cells sustain life.") to BiText("ক্লোরোপ্লাস্ট সৌরশক্তিকে খাদ্যে রূপান্তর করে, আর কোষপ্রাচীর উদ্ভিদকে দৃঢ়তা দেয়; প্রাণিকোষ চলনে ও স্নায়বিক সমন্বয়ে দক্ষ।", "Chloroplasts feed the biosphere and cell walls support tall plants; flexible animal cells enable locomotion."),
            rubricPoints = listOf(
                BiText("প্লাস্টিডের সঠিক সংজ্ঞা (১)", "Correct plastid definition (1)"),
                BiText("ATP উৎপাদনের উল্লেখ (২)", "Mentions ATP synthesis (2)"),
                BiText("গ্রানা ও স্ট্রোমার ভূমিকা (৩)", "Grana & stroma roles (3)"),
                BiText("বাস্তুতান্ত্রিক গুরুত্ব বিশ্লেষণ (৪)", "Ecological comparison (4)")
            )
        ),
        CqQuestion(
            id = "cq2",
            chapterId = 4,
            stem = BiText(
                "একটি পরীক্ষার নলে জলজ উদ্ভিদ রেখে প্রথমে সবুজ আলো এবং পরে লাল আলো ফেলা হলো। লাল আলোতে বুদ্বুদ নির্গমনের হার হঠাৎ বেড়ে গেল।",
                "An aquatic plant inside a test tube was illuminated first with green light and then red light. Oxygen bubbles rapidly increased under red light."
            ),
            ka = BiText("ATP-এর পূর্ণরূপ কী?", "Full form of ATP?") to BiText("অ্যাডিনোসিন ট্রাইফসফেট (Adenosine Triphosphate)।", "Adenosine Triphosphate."),
            kha = BiText("সালোকসংশ্লেষণকে জৈব-রাসায়নিক প্রক্রিয়া বলে কেন?", "Why is photosynthesis biochemical?") to BiText("কারণ জীবন্ত কোষের ক্লোরোফিলে রাসায়নিক বিক্রিয়ার মাধ্যমে গ্লুকোজ ও O2 উৎপন্ন হয়।", "Living cells use light energy to drive chemical synthesis of glucose."),
            ga = BiText("লাল আলোতে বুদ্বুদ বাড়ার কারণ ব্যাখ্যা করো।", "Explain why bubbles spiked in red light.") to BiText("ক্লোরোফিল লাল ও নীল আলো সর্বাধিক শোষণ করে, সবুজ আলো প্রতিফলিত করে দেয়।", "Chlorophyll absorbs red/blue photons strongly and reflects green light."),
            gha = BiText("পৃথিবীতে জীবন টিকিয়ে রাখতে উক্ত প্রক্রিয়ার গুরুত্ব মূল্যায়ন করো।", "Evaluate this process for sustaining life on Earth.") to BiText("খাদ্য উৎপাদন, O2 সরবরাহ ও CO2 ভারসাম্য রক্ষায় সালোকসংশ্লেষণ অপরিহার্য।", "Provides primary food energy, breathable O2, and balances atmospheric CO2."),
            rubricPoints = listOf(
                BiText("ATP পূর্ণরূপ সঠিক (১)", "Exact ATP expansion (1)"),
                BiText("রাসায়নিক সমীকরণ উল্লেখ (২)", "Equation referenced (2)"),
                BiText("তরঙ্গদৈর্ঘ্য শোষণ ব্যাখ্যা (৩)", "Wavelength absorption (3)"),
                BiText("খাদ্য ও O2 চক্র মূল্যায়ন (৪)", "Food & O2 balance (4)")
            )
        ),
        CqQuestion(
            id = "cq3",
            chapterId = 6,
            stem = BiText(
                "সাব্বিরের রক্তের গ্রুপ O− এবং তার বন্ধুর রক্তের গ্রুপ AB+। পরীক্ষার হলে তারা হৃৎপিণ্ডের বাম নিলয়ের প্রাচীর কেন বেশি পুরু তা নিয়ে আলোচনা করছিল।",
                "Sabbir has O− blood while his friend has AB+. They also discussed why the heart's left ventricle has the thickest wall."
            ),
            ka = BiText("অভিস্রবণ কী?", "What is osmosis?") to BiText("অর্ধভেদ্য পর্দার মধ্য দিয়ে কম ঘনত্ব থেকে বেশি ঘনত্বের দিকে দ্রাবক অণুর চলাচল।", "Water diffusion across a semipermeable membrane toward higher solute."),
            kha = BiText("পালমোনারি ধমনির ব্যতিক্রম ধর্ম কী?", "Exception of pulmonary artery?") to BiText("ধমনি হয়েও এটি CO2 যুক্ত রক্ত ডান নিলয় থেকে ফুসফুসে বহন করে।", "It is an artery carrying deoxygenated blood to the lungs."),
            ga = BiText("সাব্বির তার বন্ধুকে রক্ত দিতে পারবে কি না যুক্তি দাও।", "Justify whether Sabbir can donate blood to his friend.") to BiText("হ্যাঁ, O− সার্বজনীন দাতা এবং AB+ সার্বজনীন গ্রহীতা; কোনো অ্যান্টিজেন-অ্যান্টিবডি বিক্রিয়া হবে না।", "Yes! O− lacks antigens and AB+ lacks antibodies, preventing agglutination."),
            gha = BiText("বাম নিলয়ের পুরু প্রাচীর মানবদেহে রক্ত সঞ্চালনে কেন অপরিহার্য?", "Why is the thick left ventricle wall vital?") to BiText("সারা দেহের উচ্চ রক্তচাপ বজায় রেখে মাথা থেকে পা পর্যন্ত O2 যুক্ত রক্ত পৌঁছাতে শক্তিশালী সংকোচন দরকার।", "It generates high systolic pressure to pump oxygenated blood body-wide."),
            rubricPoints = listOf(
                BiText("অভিস্রবণ সংজ্ঞা (১)", "Osmosis definition (1)"),
                BiText("CO2 যুক্ত রক্তের উল্লেখ (২)", "Deoxygenated exception (2)"),
                BiText("অ্যান্টিজেন-অ্যান্টিবডি যুক্তি (৩)", "Antigen-antibody logic (3)"),
                BiText("উচ্চ চাপ ও সঞ্চালন বিশ্লেষণ (৪)", "Systemic pressure analysis (4)")
            )
        )
    )

    val vivaQuestions: List<VivaQuestion> = listOf(
        VivaQuestion("v1", 2, BiText("মাইটোকন্ড্রিয়াকে কেন কোষের শক্তিঘর বলা হয়?", "Why is mitochondria called the powerhouse?"), BiText("এখানে সবাত শ্বসনের মাধ্যমে গ্লুকোজ জারিত হয়ে ATP উৎপন্ন হয়।", "It oxidizes glucose during aerobic respiration to synthesize ATP."), listOf("atp", "শ্বসন", "শক্তি", "respiration", "energy", "cristae", "ক্রিস্টি")),
        VivaQuestion("v2", 4, BiText("সালোকসংশ্লেষণের দুটি পর্যায় কী কী?", "Name the two stages of photosynthesis."), BiText("আলোক পর্যায় (গ্রানায়) ও অন্ধকার পর্যায় বা ক্যালভিন চক্র (স্ট্রোমায়)।", "Light reaction in grana and dark/Calvin cycle in stroma."), listOf("আলোক", "অন্ধকার", "light", "dark", "calvin", "grana", "stroma", "গ্রানা", "স্ট্রোমা")),
        VivaQuestion("v3", 6, BiText("O− রক্তকে সার্বজনীন দাতা বলা হয় কেন?", "Why is O− called the universal donor?"), BiText("এতে A, B বা Rh কোনো অ্যান্টিজেন থাকে না তাই গ্রহীতার রক্তে জমাট বাঁধে না।", "It lacks A, B, and Rh antigens so it avoids agglutination."), listOf("antigen", "অ্যান্টিজেন", "rh", "জমাট", "agglutination")),
        VivaQuestion("v4", 8, BiText("নেফ্রনের কাজ কী?", "What is the main function of a nephron?"), BiText("রক্ত পরিশোধন, অপ্রয়োজনীয় বর্জ্য অপসারণ ও মূত্র উৎপাদন।", "Filters blood, reabsorbs essentials, and forms urine."), listOf("রক্ত", "ছাঁক", "মূত্র", "filter", "urine", "waste", "বর্জ্য")),
        VivaQuestion("v5", 12, BiText("DNA ও RNA-এর একটি প্রধান পার্থক্য বলো।", "Give one key difference between DNA and RNA."), BiText("DNA দ্বিসূত্রক ও থাইমিনযুক্ত; RNA একসূত্রক ও ইউরাসিলযুক্ত।", "DNA is double-stranded with Thymine; RNA is single-stranded with Uracil."), listOf("দ্বিসূত্রক", "থাইমিন", "ইউরাসিল", "double", "single", "thymine", "uracil")),
        VivaQuestion("v6", 14, BiText("আণবিক কাঁচি কোন এনজাইমকে বলে?", "Which enzyme is called molecular scissors?"), BiText("রেস্ট্রিকশন এনজাইম, যা DNA অণুকে নির্দিষ্ট স্থানে কাটে।", "Restriction enzyme, which cuts DNA at specific sequences."), listOf("restriction", "রেস্ট্রিকশন", "dna", "কাটে", "cut"))
    )

    val comparisons: List<ComparisonCard> = listOf(
        ComparisonCard(
            "cmp_mit_mei",
            BiText("মাইটোসিস বনাম মিয়োসিস", "Mitosis vs Meiosis"),
            BiText("মাইটোসিস", "Mitosis"),
            BiText("মিয়োসিস", "Meiosis"),
            listOf(
                ComparisonRow(BiText("স্থান", "Location"), BiText("দেহকোষ", "Somatic cells"), BiText("জনন মাতৃকোষ", "Germ cells")),
                ComparisonRow(BiText("অপত্য কোষ", "Daughter cells"), BiText("২টি (2n)", "2 diploid"), BiText("৪টি (n)", "4 haploid")),
                ComparisonRow(BiText("ক্রসিং ওভার", "Crossing over"), BiText("ঘটে না", "Absent"), BiText("ঘটে", "Occurs")),
                ComparisonRow(BiText("ভূমিকা", "Role"), BiText("বৃদ্ধি ও ক্ষয়পূরণ", "Growth & repair"), BiText("জনন ও বৈচিত্র্য", "Gametes & variation"))
            )
        ),
        ComparisonCard(
            "cmp_art_vein",
            BiText("ধমনি বনাম শিরা", "Artery vs Vein"),
            BiText("ধমনি", "Artery"),
            BiText("শিরা", "Vein"),
            listOf(
                ComparisonRow(BiText("দিক", "Direction"), BiText("হৃৎপিণ্ড → দেহ", "Heart → Body"), BiText("দেহ → হৃৎপিণ্ড", "Body → Heart")),
                ComparisonRow(BiText("রক্ত", "Blood"), BiText("O2 যুক্ত (ব্যতিক্রম পালমোনারি)", "O2-rich (exc. pulmonary)"), BiText("CO2 যুক্ত (ব্যতিক্রম পালমোনারি)", "CO2-rich (exc. pulmonary)")),
                ComparisonRow(BiText("প্রাচীর", "Wall"), BiText("পুরু ও স্থিতিস্থাপক", "Thick & elastic"), BiText("পাতলা", "Thinner")),
                ComparisonRow(BiText("কপাটিকা", "Valves"), BiText("নেই", "Absent"), BiText("আছে", "Present"))
            )
        ),
        ComparisonCard(
            "cmp_plant_animal",
            BiText("উদ্ভিদ বনাম প্রাণিকোষ", "Plant vs Animal Cell"),
            BiText("উদ্ভিদকোষ", "Plant Cell"),
            BiText("প্রাণিকোষ", "Animal Cell"),
            listOf(
                ComparisonRow(BiText("কোষপ্রাচীর", "Cell wall"), BiText("আছে (সেলুলোজ)", "Present (cellulose)"), BiText("নেই", "Absent")),
                ComparisonRow(BiText("প্লাস্টিড", "Plastids"), BiText("আছে", "Present"), BiText("নেই", "Absent")),
                ComparisonRow(BiText("কোষগহ্বর", "Vacuole"), BiText("বড় ও কেন্দ্রীয়", "Large central"), BiText("ছোট/অনুপস্থিত", "Small or absent")),
                ComparisonRow(BiText("সেন্ট্রোসোম", "Centrosome"), BiText("নেই", "Absent"), BiText("আছে", "Present"))
            )
        ),
        ComparisonCard(
            "cmp_dna_rna",
            BiText("DNA বনাম RNA", "DNA vs RNA"),
            BiText("DNA", "DNA"),
            BiText("RNA", "RNA"),
            listOf(
                ComparisonRow(BiText("সূত্রক", "Strands"), BiText("দ্বিসূত্রক", "Double helix"), BiText("একসূত্রক", "Single strand")),
                ComparisonRow(BiText("শর্করা", "Sugar"), BiText("ডিঅক্সিরাইবোজ", "Deoxyribose"), BiText("রাইবোজ", "Ribose")),
                ComparisonRow(BiText("ক্ষারক", "Base"), BiText("থাইমিন (T)", "Thymine (T)"), BiText("ইউরাসিল (U)", "Uracil (U)"))
            )
        ),
        ComparisonCard(
            "cmp_aero_anaero",
            BiText("সবাত বনাম অবাত শ্বসন", "Aerobic vs Anaerobic"),
            BiText("সবাত", "Aerobic"),
            BiText("অবাত", "Anaerobic"),
            listOf(
                ComparisonRow(BiText("অক্সিজেন", "Oxygen"), BiText("প্রয়োজন", "Required"), BiText("প্রয়োজন নেই", "Not required")),
                ComparisonRow(BiText("ATP উৎপাদন", "ATP Yield"), BiText("৩৮টি ATP", "38 ATP"), BiText("২টি ATP", "2 ATP")),
                ComparisonRow(BiText("স্থান", "Site"), BiText("সাইটোপ্লাজম + মাইটোকন্ড্রিয়া", "Cytoplasm + Mitochondria"), BiText("শুধু সাইটোপ্লাজম", "Cytoplasm only"))
            )
        )
    )

    val diagramDrills: List<DiagramDrillItem> = listOf(
        DiagramDrillItem(
            "drill_cell",
            "plant_cell",
            BiText("উদ্ভিদ কোষের ব্লাইন্ড লেবেল ড্রিল", "Plant Cell Blind Label Drill"),
            listOf(
                "pc_wall" to BiText("কোষপ্রাচীর", "Cell Wall"),
                "pc_vac" to BiText("কোষগহ্বর", "Central Vacuole"),
                "pc_nuc" to BiText("নিউক্লিয়াস", "Nucleus"),
                "pc_chl" to BiText("ক্লোরোপ্লাস্ট", "Chloroplast")
            )
        ),
        DiagramDrillItem(
            "drill_heart",
            "heart",
            BiText("হৃৎপিণ্ডের প্রকোষ্ঠ ড্রিল", "Heart Chambers Drill"),
            listOf(
                "h_ra" to BiText("ডান অলিন্দ", "Right Atrium"),
                "h_rv" to BiText("ডান নিলয়", "Right Ventricle"),
                "h_la" to BiText("বাম অলিন্দ", "Left Atrium"),
                "h_lv" to BiText("বাম নিলয়", "Left Ventricle")
            )
        ),
        DiagramDrillItem(
            "drill_nephron",
            "nephron",
            BiText("নেফ্রন লেবেল ড্রিল", "Nephron Label Drill"),
            listOf(
                "n_glo" to BiText("গ্লোমেরুলাস", "Glomerulus"),
                "n_bow" to BiText("বোম্যান্স ক্যাপসুল", "Bowman's Capsule"),
                "n_hen" to BiText("হেনলির লুপ", "Loop of Henle"),
                "n_cd" to BiText("সংগ্রাহী নালী", "Collecting Duct")
            )
        )
    )

    val videoStories: List<VideoStoryCard> = listOf(
        VideoStoryCard(
            "vs1", 4, BiText("সালোকসংশ্লেষণের ২ মিনিটের গল্প", "Photosynthesis in 2 Minutes"), "2:15",
            "https://www.youtube.com/results?search_query=class+9+10+photosynthesis+bangla",
            listOf(
                BiText("১. সূর্যের আলো", "1. Sunlight hits leaf") to BiText("ক্লোরোফিল লাল ও নীল ফোটন শোষণ করে।", "Chlorophyll absorbs red & blue photons."),
                BiText("২. পানির বিভাজন", "2. Water splits") to BiText("H2O ভেঙে O2 মুক্ত হয় ও ATP তৈরি হয়।", "H2O splits releasing O2 and forming ATP."),
                BiText("৩. গ্লুকোজ সংশ্লেষণ", "3. Glucose forms") to BiText("স্ট্রোমায় CO2 থেকে শর্করা তৈরি হয়।", "Stroma fixes CO2 into sugar.")
            )
        ),
        VideoStoryCard(
            "vs2", 6, BiText("হৃৎপিণ্ড কীভাবে পাম্প করে?", "How the Human Heart Pumps"), "1:50",
            "https://www.youtube.com/results?search_query=human+heart+circulation+bangla+animation",
            listOf(
                BiText("১. ডান অলিন্দে আগমন", "1. Right Atrium fills") to BiText("সারা দেহ থেকে CO2 যুক্ত রক্ত আসে।", "Deoxygenated blood enters via vena cava."),
                BiText("২. ফুসফুসে প্রেরণ", "2. Lungs oxygenate") to BiText("ডান নিলয় ফুসফুসে রক্ত পাঠায়।", "Right ventricle pumps to lungs."),
                BiText("৩. সারা দেহে O2", "3. Body-wide supply") to BiText("বাম নিলয় মহাধমনি দিয়ে রক্ত ছড়ায়।", "Left ventricle pumps via aorta.")
            )
        ),
        VideoStoryCard(
            "vs3", 12, BiText("DNA ডাবল হেলিক্স ও বংশগতি", "DNA Double Helix Explained"), "2:40",
            "https://www.youtube.com/results?search_query=dna+double+helix+ssc+biology+bangla",
            listOf(
                BiText("১. সিঁড়ির কাঠামো", "1. Ladder strands") to BiText("সুগার-ফসফেট তৈরি করে বাইরের রেলিং।", "Sugar-phosphate forms the backbone."),
                BiText("২. বেস পেয়ারিং", "2. Base pairing") to BiText("A=T দুটি ও G≡C তিনটি বন্ডে জোড়া বাঁধে।", "A=T (2 bonds) and G≡C (3 bonds)."),
                BiText("৩. জিনগত তথ্য", "3. Genetic code") to BiText("পিতামাতা থেকে সন্তানে বৈশিষ্ট্য বাহিত হয়।", "Code passes traits across generations.")
            )
        ),
        VideoStoryCard(
            "vs4", 8, BiText("নেফ্রন ছাঁকন প্রক্রিয়া", "Nephron Filtration Story"), "1:35",
            "https://www.youtube.com/results?search_query=nephron+structure+ssc+biology+bangla",
            listOf(
                BiText("১. আল্ট্রাফিল্ট্রেশন", "1. Ultrafiltration") to BiText("গ্লোমেরুলাস থেকে তরল বোম্যান্স ক্যাপসুলে আসে।", "Fluid filters into Bowman's capsule."),
                BiText("২. পুনঃশোষণ", "2. Reabsorption") to BiText("হেনলির লুপ পানি ও লবণ ফিরিয়ে নেয়।", "Loop of Henle recovers water & ions."),
                BiText("৩. মূত্র নিষ্কাশন", "3. Urine excretion") to BiText("সংগ্রাহী নালী দিয়ে বর্জ্য বেরিয়ে যায়।", "Collecting duct channels final urine.")
            )
        )
    )

    val badges: List<BadgeItem> = listOf(
        BadgeItem("b1", BiText("কোষ অনুসন্ধানকারী", "Cell Explorer"), BiText("১০০ XP অর্জন", "Reach 100 XP"), 100),
        BadgeItem("b2", BiText("ল্যাব সাইন্টিস্ট", "Lab Scientist"), BiText("৩০০ XP অর্জন", "Reach 300 XP"), 300),
        BadgeItem("b3", BiText("DNA মাস্টার", "DNA Master"), BiText("৬০০ XP অর্জন", "Reach 600 XP"), 600),
        BadgeItem("b4", BiText("SSC বায়ো চ্যাম্প", "SSC Bio Champ"), BiText("১০০০ XP অর্জন", "Reach 1000 XP"), 1000)
    )

    val sampleLeaderboard: List<LeaderboardEntry> = listOf(
        LeaderboardEntry("Md Shadman Zunaid Nahin", 1280, 14, 96),
        LeaderboardEntry("Tasnim Tabassum", 940, 10, 91),
        LeaderboardEntry("Ariful Islam", 810, 7, 88),
        LeaderboardEntry("Nusrat Jahan", 620, 5, 84)
    )
}
