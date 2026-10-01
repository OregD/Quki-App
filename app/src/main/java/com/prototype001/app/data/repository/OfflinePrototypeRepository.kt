package com.prototype001.app.data.repository

import com.prototype001.app.data.local.dao.PrototypeDao
import com.prototype001.app.data.local.entity.AssessmentBlueprintEntity
import com.prototype001.app.data.local.entity.BlueprintObjectiveEntity
import com.prototype001.app.data.local.entity.BookFamilyEntity
import com.prototype001.app.data.local.entity.BookSourceEntity
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.local.entity.LearningObjectiveEntity
import com.prototype001.app.data.local.entity.QuestionEntity
import com.prototype001.app.data.local.entity.SkillEntity
import com.prototype001.app.domain.enums.Difficulty
import com.prototype001.app.domain.enums.ObjectiveSourceType
import com.prototype001.app.domain.enums.QuestionType
import com.prototype001.app.domain.enums.Representation
import com.prototype001.app.domain.enums.SourceType
import com.prototype001.app.domain.enums.ValidationStatus
import com.prototype001.app.domain.mapper.QuestionMapper
import com.prototype001.app.domain.model.AnswerData
import com.prototype001.app.domain.model.DisplayContent
import com.prototype001.app.domain.model.LearningResult
import com.prototype001.app.domain.model.Question
import com.prototype001.app.domain.model.SourceEvidence
import com.prototype001.app.domain.repository.PrototypeRepository
import java.util.Locale
import javax.inject.Inject

class OfflinePrototypeRepository @Inject constructor(
    private val dao: PrototypeDao
) : PrototypeRepository {

    companion object {
        private val resultCache = mutableMapOf<String, LearningResult>()
    }

    override suspend fun seedInitialData() {
        // Stop the script if the database is already seeded with questions
        if (dao.getQuestionsForBlueprint("DAO-BI-01").isNotEmpty()) return

        val familyId = "BI-G1-AKUBISA"
        val sourceId = "BI-G1-AKUBISA-REV"
        val chapterId = "BI-G1-CH01"

        val defaultEvidence = SourceEvidence(sourceId, chapterId, null, null)

        dao.insertBookFamily(
            BookFamilyEntity(
                familyId,
                "Bahasa Indonesia Grade 1",
                "SD/MI Kelas 1",
                "Bahasa Indonesia",
                "Kurikulum Merdeka"
            )
        )
        dao.insertBookSource(
            BookSourceEntity(
                sourceId,
                familyId,
                SourceType.STUDENT_BOOK,
                "Bahasa Indonesia: Aku Bisa! untuk SD/MI Kelas I",
                "Sofie Dewayani",
                "Kementerian Pendidikan",
                "2023",
                "Revisi",
                "978-623-118-362-0",
                "Creative Commons"
            )
        )

        // --- INDEX ALL 8 CHAPTERS ---
        val chapters = listOf(
            ChapterEntity("BI-G1-CH01", sourceId, 1, "Bab 1 - Bunyi Apa?", "Bab 1: Bunyi Apa?", "1-26"),
            ChapterEntity("BI-G1-CH02", sourceId, 2, "Bab 2 - Ayo, Bermain!", "Bab 2: Ayo, Bermain!", "27-54"),
            ChapterEntity("BI-G1-CH03", sourceId, 3, "Bab 3 - Awas Kuman!", "Bab 3: Awas Kuman!", "55-82"),
            ChapterEntity("BI-G1-CH04", sourceId, 4, "Bab 4 - Aku Bisa!", "Bab 4: Aku Bisa!", "83-108"),
            ChapterEntity("BI-G1-CH05", sourceId, 5, "Bab 5 - Teman Baru", "Bab 5: Teman Baru", "109-136"),
            ChapterEntity("BI-G1-CH06", sourceId, 6, "Bab 6 - Temanku Berbeda", "Bab 6: Temanku Berbeda", "139-164"),
            ChapterEntity("BI-G1-CH07", sourceId, 7, "Bab 7 - Aku Ingin", "Bab 7: Aku Ingin", "165-194"),
            ChapterEntity("BI-G1-CH08", sourceId, 8, "Bab 8 - Di Sekitar Rumah", "Bab 8: Di Sekitar Rumah", "195-221")
        )
        dao.insertChapters(chapters)

        val skills = listOf(
            SkillEntity("LISTENING", "Listening", "Menyimak"),
            SkillEntity("SPEAKING", "Speaking", "Berbicara"),
            SkillEntity("READING", "Reading", "Membaca"),
            SkillEntity("WRITING", "Writing", "Menulis"),
            SkillEntity("SOUND_AWARENESS", "Sound Awareness", "Kesadaran Bunyi")
        )
        dao.insertSkills(skills)

        // --- REGISTER LEARNING OBJECTIVES FOR ALL 8 CHAPTERS ---
        val objectives = listOf(
            LearningObjectiveEntity("LO-BI1-TP01", "BI-G1-CH01", "LISTENING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Menyimak cerita Bola Boni.", "Menyimak cerita yang dibacakan guru.", defaultEvidence),
            LearningObjectiveEntity("LO-BI1-TP02", "BI-G1-CH01", "SOUND_AWARENESS", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Membaca huruf B dan suku kata ba-bi-bu-be-bo.", "Membaca dan menulis huruf B/b.", defaultEvidence),
            LearningObjectiveEntity("LO-BI2-TP01", "BI-G1-CH02", "READING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Membaca suku kata ha-hi-hu-he-ho dan ca-ci-cu-ce-co.", "Membaca dan menulis suku kata h dan c.", defaultEvidence),
            LearningObjectiveEntity("LO-BI3-TP01", "BI-G1-CH03", "LISTENING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Mengamati kuman dan kebersihan.", "Mengamati gambar kuman.", defaultEvidence),
            LearningObjectiveEntity("LO-BI3-TP02", "BI-G1-CH03", "READING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Membaca suku kata ka-ki-ku-ke-ko.", "Membaca dan menulis suku kata k.", defaultEvidence),
            LearningObjectiveEntity("LO-BI4-TP01", "BI-G1-CH04", "SPEAKING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Menirukan gerak hewan dan permainan.", "Menirukan gerakan dalam cerita.", defaultEvidence),
            LearningObjectiveEntity("LO-BI4-TP02", "BI-G1-CH04", "READING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Membaca suku kata la-li-lu-le-lo.", "Membaca dan menulis suku kata l.", defaultEvidence),
            LearningObjectiveEntity("LO-BI5-TP01", "BI-G1-CH05", "SPEAKING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Empat kata ajaib kesopanan.", "Mengenali kata-kata sopan.", defaultEvidence),
            LearningObjectiveEntity("LO-BI5-TP02", "BI-G1-CH05", "WRITING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Tanda titik pada akhir kalimat.", "Mengenali tanda titik (.).", defaultEvidence),
            LearningObjectiveEntity("LO-BI5-TP03", "BI-G1-CH05", "READING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Membaca suku kata ma-mi-mu-me-mo.", "Membaca dan menulis suku kata m.", defaultEvidence),
            LearningObjectiveEntity("LO-BI6-TP01", "BI-G1-CH06", "READING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Membaca suku kata ga-gi-gu-ge-go.", "Membaca dan menulis suku kata g.", defaultEvidence),
            LearningObjectiveEntity("LO-BI6-TP02", "BI-G1-CH06", "READING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Menghitung benda/anak berdasarkan ciri.", "Menghitung benda dalam gambar.", defaultEvidence),
            LearningObjectiveEntity("LO-BI7-TP01", "BI-G1-CH07", "READING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Bentuk uang logam dan kertas.", "Mengenali bentuk uang.", defaultEvidence),
            LearningObjectiveEntity("LO-BI7-TP02", "BI-G1-CH07", "WRITING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Kebutuhan dan keinginan.", "Membaca dan menulis kata sederhana.", defaultEvidence),
            LearningObjectiveEntity("LO-BI8-TP01", "BI-G1-CH08", "LISTENING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Arah dan posisi.", "Mengenali arah.", defaultEvidence),
            LearningObjectiveEntity("LO-BI8-TP02", "BI-G1-CH08", "READING", ObjectiveSourceType.OFFICIAL_EXPLICIT, "Petugas berseragam dan keselamatan.", "Membaca dan menulis tentang letak dan petugas.", defaultEvidence)
        )
        dao.insertObjectives(objectives)

        // --- REGISTER ALL DERIVED ASSESSMENT BLUEPRINTS & BLUEPRINT OBJECTIVES (DAO-BI-01 to DAO-BI-16) ---
        val blueprintMapping = listOf(
            "DAO-BI-01" to ("BO-1" to "LO-BI1-TP01"),
            "DAO-BI-02" to ("BO-2" to "LO-BI1-TP02"),
            "DAO-BI-03" to ("BO-3" to "LO-BI2-TP01"),
            "DAO-BI-04" to ("BO-4" to "LO-BI2-TP01"),
            "DAO-BI-05" to ("BO-5" to "LO-BI3-TP01"),
            "DAO-BI-06" to ("BO-6" to "LO-BI3-TP02"),
            "DAO-BI-07" to ("BO-7" to "LO-BI4-TP01"),
            "DAO-BI-08" to ("BO-8" to "LO-BI4-TP02"),
            "DAO-BI-09" to ("BO-9" to "LO-BI5-TP01"),
            "DAO-BI-10" to ("BO-10" to "LO-BI5-TP03"),
            "DAO-BI-11" to ("BO-11" to "LO-BI6-TP01"),
            "DAO-BI-12" to ("BO-12" to "LO-BI6-TP02"),
            "DAO-BI-13" to ("BO-13" to "LO-BI7-TP01"),
            "DAO-BI-14" to ("BO-14" to "LO-BI7-TP02"),
            "DAO-BI-15" to ("BO-15" to "LO-BI8-TP01"),
            "DAO-BI-16" to ("BO-16" to "LO-BI8-TP02")
        )

        for ((index, entry) in blueprintMapping.withIndex()) {
            val bpId = entry.first
            val (boId, objId) = entry.second
            val chapterNum = (index / 2) + 1
            val chId = "BI-G1-CH${String.format(Locale.ROOT, "%02d", chapterNum)}"
            val ev = SourceEvidence(sourceId, chId, null, null)

            dao.insertAssessmentBlueprint(
                AssessmentBlueprintEntity(bpId, "Blueprint for $bpId", sourceId)
            )
            dao.insertBlueprintObjective(
                BlueprintObjectiveEntity(
                    boId,
                    bpId,
                    objId,
                    20,
                    "[]", "{}", "{}",
                    ev
                )
            )
        }

        // --- CANONICAL QUESTION BANK (160 ITEMS / 20 PER CHAPTER) ---
        val q = mutableListOf<QuestionEntity>()

        // === CHAPTER 1 QUESTIONS (20 ITEMS) ===
        q.add(createMCQ("BI-G1-CH01-Q01", "BO-1", "LO-BI1-TP01", Difficulty.EASY, "Suara petir terdengar sangat...", listOf("Keras", "Pelan", "Sunyi", "Merdu"), 0, "Suara petir menggelegar sehingga terdengar sangat keras.", SourceEvidence(sourceId, "BI-G1-CH01", "2-15", "Bunyi keras dan pelan")))
        q.add(createMCQ("BI-G1-CH01-Q02", "BO-1", "LO-BI1-TP01", Difficulty.EASY, "Manakah suara yang terdengar pelan?", listOf("Orang berbisik", "Klakson mobil", "Suara petir", "Suara sirine"), 0, "Bisikan menghasilkan suara yang pelan.", SourceEvidence(sourceId, "BI-G1-CH01", "15-15", "Bunyi pelan")))
        q.add(createMCQ("BI-G1-CH01-Q03", "BO-1", "LO-BI1-TP01", Difficulty.EASY, "Kucing bersuara...", listOf("Meong", "Kukuruyuk", "Mbeee", "Gukguk"), 0, "Suara tiruan kucing adalah meong.", SourceEvidence(sourceId, "BI-G1-CH01", "12-14", "Bunyi binatang")))
        q.add(createMCQ("BI-G1-CH01-Q04", "BO-1", "LO-BI1-TP01", Difficulty.EASY, "Suara bola jatuh ke air adalah...", listOf("Byur", "Prok prok", "Din din", "Krik krik"), 0, "Benda jatuh ke air berbunyi byur.", SourceEvidence(sourceId, "BI-G1-CH01", "3-7", "Cerita Bola Boni")))
        q.add(createMCQ("BI-G1-CH01-Q05", "BO-1", "LO-BI1-TP02", Difficulty.EASY, "Nama benda 'buku' diawali dengan huruf...", listOf("B", "C", "D", "K"), 0, "Kata 'buku' diawali huruf B.", SourceEvidence(sourceId, "BI-G1-CH01", "8-10", "Abjad dan huruf B")))
        q.add(createMCQ("BI-G1-CH01-Q06", "BO-1", "LO-BI1-TP02", Difficulty.EASY, "Suku kata pertama dari kata 'baju' adalah...", listOf("ba", "bi", "bu", "bo"), 0, "Kata 'baju' diawali suku kata ba-.", SourceEvidence(sourceId, "BI-G1-CH01", "17-20", "Suku kata ba-bi-bu-be-bo")))
        q.add(createMCQ("BI-G1-CH01-Q07", "BO-1", "LO-BI1-TP02", Difficulty.EASY, "Suku kata pertama dari kata 'bola' adalah...", listOf("bo", "be", "ba", "bi"), 0, "Kata 'bola' diawali suku kata bo-.", SourceEvidence(sourceId, "BI-G1-CH01", "17-20", "Suku kata ba-bi-bu-be-bo")))
        q.add(createMCQ("BI-G1-CH01-Q08", "BO-1", "LO-BI1-TP01", Difficulty.EASY, "Tokoh yang mencari bola birunya dalam cerita Bab 1 bernama...", listOf("Boni", "Caca", "Dilo", "Bayu"), 0, "Tokoh utama cerita Bab 1 adalah Boni.", SourceEvidence(sourceId, "BI-G1-CH01", "3-7", "Cerita Bola Boni")))
        q.add(createMCQ("BI-G1-CH01-Q09", "BO-1", "LO-BI1-TP01", Difficulty.EASY, "Warna bola milik Boni adalah...", listOf("Biru", "Merah", "Hijau", "Kuning"), 0, "Bola Boni berwarna biru.", SourceEvidence(sourceId, "BI-G1-CH01", "3-7", "Cerita Bola Boni")))
        q.add(createMCQ("BI-G1-CH01-Q10", "BO-1", "LO-BI1-TP02", Difficulty.EASY, "Manakah huruf B kapital (besar)?", listOf("B", "b", "d", "p"), 0, "Huruf 'B' adalah bentuk B kapital.", SourceEvidence(sourceId, "BI-G1-CH01", "8-10", "Huruf B/b")))
        q.add(createMCQ("BI-G1-CH01-Q11", "BO-1", "LO-BI1-TP01", Difficulty.MEDIUM, "Bunyi jam dinding 'tik-tik-tik' termasuk bunyi yang...", listOf("Pelan", "Keras", "Menggelegar", "Bising"), 0, "Detak jam dinding tergolong bunyi pelan.", SourceEvidence(sourceId, "BI-G1-CH01", "12-15", "Bunyi di sekitar")))
        q.add(createMCQ("BI-G1-CH01-Q12", "BO-1", "LO-BI1-TP02", Difficulty.MEDIUM, "Suku kata 'bi-' terdapat pada kata...", listOf("Biru", "Boni", "Batu", "Baju"), 0, "Kata 'biru' diawali dengan suku kata bi-.", SourceEvidence(sourceId, "BI-G1-CH01", "17-20", "Suku kata ba-bi-bu-be-bo")))
        q.add(createMCQ("BI-G1-CH01-Q13", "BO-1", "LO-BI1-TP02", Difficulty.MEDIUM, "Kata 'bebek' diawali dengan suku kata...", listOf("be", "ba", "bu", "bo"), 0, "Kata 'bebek' diawali suku kata be-.", SourceEvidence(sourceId, "BI-G1-CH01", "17-20", "Suku kata ba-bi-bu-be-bo")))
        q.add(createMCQ("BI-G1-CH01-Q14", "BO-1", "LO-BI1-TP01", Difficulty.MEDIUM, "Bunyi klakson mobil 'tin-tin!' berguna untuk...", listOf("Memberi tanda peringatan", "Menidurkan bayi", "Memanggil hujan", "Menyiram bunga"), 0, "Klakson kendaraan berguna memberi tanda peringatan.", SourceEvidence(sourceId, "BI-G1-CH01", "12-15", "Bunyi kendaraan")))
        q.add(createMCQ("BI-G1-CH01-Q15", "BO-1", "LO-BI1-TP02", Difficulty.MEDIUM, "Saat berkenalan dengan teman baru, kita menyebutkan...", listOf("Nama", "Umur kucing", "Makanan tetangga", "Warna baju"), 0, "Saat berkenalan kita menyebutkan nama diri.", SourceEvidence(sourceId, "BI-G1-CH01", "11-11", "Kartu nama dan perkenalan")))
        q.add(createMCQ("BI-G1-CH01-Q16", "BO-1", "LO-BI1-TP01", Difficulty.MEDIUM, "Suara anak berbisik menghasilkan bunyi yang...", listOf("Pelan", "Keras", "Sangat bising", "Nyaring"), 0, "Berbisik adalah berbicara dengan suara pelan.", SourceEvidence(sourceId, "BI-G1-CH01", "15-15", "Bunyi keras dan pelan")))
        q.add(createShortAnswer("BI-G1-CH01-Q17", "BO-1", "LO-BI1-TP02", Difficulty.MEDIUM, "Tuliskan suku kata pertama dari kata 'batu'!", listOf("ba", "Ba", "BA"), "Kata 'batu' diawali suku kata ba-.", SourceEvidence(sourceId, "BI-G1-CH01", "17-20", "Suku kata ba-bi-bu-be-bo")))
        q.add(createTraceLetter("BI-G1-CH01-Q18", "BO-1", "LO-BI1-TP02", Difficulty.HARD, "Tebalkan huruf B kapital di lembar latihanmu.", "Latihan menulis tegak teguh huruf B.", SourceEvidence(sourceId, "BI-G1-CH01", "8-10", "Menulis huruf B")))
        q.add(createOralResponse("BI-G1-CH01-Q19", "BO-1", "LO-BI1-TP02", Difficulty.HARD, "Sebutkan dua benda di sekitarmu yang diawali dengan huruf b!", "Menyebutkan kosakata diawali huruf b.", SourceEvidence(sourceId, "BI-G1-CH01", "17-20", "Membaca dan berbicara")))
        q.add(createMCQ("BI-G1-CH01-Q20", "BO-1", "LO-BI1-TP02", Difficulty.HARD, "Manakah kelompok kata yang semuanya diawali huruf B?", listOf("Batu, Baju, Bola", "Cangkir, Hidung, Kaki", "Meja, Pintu, Rumah", "Kura-kura, Kelinci, Kuda"), 0, "Batu, Baju, dan Bola semuanya diawali huruf B.", SourceEvidence(sourceId, "BI-G1-CH01", "17-20", "Kosakata huruf B")))
        // === CHAPTER 2 QUESTIONS (20 ITEMS) ===
        q.add(createMCQ("BI-G1-CH02-Q01", "BO-3", "LO-BI2-TP01", Difficulty.EASY, "Tempat bermain layang-layang yang aman adalah di...", listOf("Lapangan terbuka", "Jalan raya", "Atap rumah", "Dekat rel kereta"), 0, "Lapangan terbuka aman dari bahaya kendaraan dan listrik.", SourceEvidence(sourceId, "BI-G1-CH02", "42-42", "Tempat bermain aman")))
        q.add(createMCQ("BI-G1-CH02-Q02", "BO-3", "LO-BI2-TP01", Difficulty.EASY, "Kegiatan bermain yang TIDAK aman adalah...", listOf("Bermain dekat kompor menyala", "Bermain ayunan di taman", "Bermain kelereng di teras", "Bermain lego di kamar"), 0, "Bermain dekat kompor berbahaya karena api panas.", SourceEvidence(sourceId, "BI-G1-CH02", "33-42", "Bermain aman")))
        q.add(createMCQ("BI-G1-CH02-Q03", "BO-3", "LO-BI2-TP01", Difficulty.EASY, "Kalimat 'Hati-hati!' diakhiri dengan tanda...", listOf("Seru (!)", "Titik (.)", "Tanya (?)", "Koma (,)"), 0, "Kalimat peringatan menggunakan tanda seru (!).", SourceEvidence(sourceId, "BI-G1-CH02", "35-37", "Tanda baca seru")))
        q.add(createMCQ("BI-G1-CH02-Q04", "BO-3", "LO-BI2-TP01", Difficulty.EASY, "Kalimat 'Siapa namamu?' diakhiri dengan tanda...", listOf("Tanya (?)", "Seru (!)", "Titik (.)", "Koma (,)"), 0, "Kalimat pertanyaan menggunakan tanda tanya (?).", SourceEvidence(sourceId, "BI-G1-CH02", "35-37", "Tanda baca tanya")))
        q.add(createMCQ("BI-G1-CH02-Q05", "BO-3", "LO-BI2-TP01", Difficulty.EASY, "Kata 'hidung' diawali dengan huruf...", listOf("H", "C", "B", "M"), 0, "Kata 'hidung' diawali huruf H.", SourceEvidence(sourceId, "BI-G1-CH02", "38-41", "Huruf H/h")))
        q.add(createMCQ("BI-G1-CH02-Q06", "BO-3", "LO-BI2-TP01", Difficulty.EASY, "Suku kata pertama dari kata 'hari' adalah...", listOf("ha", "hi", "hu", "he"), 0, "Kata 'hari' diawali suku kata ha-.", SourceEvidence(sourceId, "BI-G1-CH02", "38-41", "Suku kata ha-hi-hu-he-ho")))
        q.add(createMCQ("BI-G1-CH02-Q07", "BO-3", "LO-BI2-TP01", Difficulty.EASY, "Suku kata pertama dari kata 'cacing' adalah...", listOf("ca", "ci", "cu", "ce"), 0, "Kata 'cacing' diawali suku kata ca-.", SourceEvidence(sourceId, "BI-G1-CH02", "42-47", "Suku kata ca-ci-cu-ce-co")))
        q.add(createMCQ("BI-G1-CH02-Q08", "BO-3", "LO-BI2-TP01", Difficulty.EASY, "Hewan belang yang melompat dan mengaum diawali huruf h adalah...", listOf("Harimau", "Kucing", "Kelinci", "Kuda"), 0, "Harimau diawali dengan huruf h.", SourceEvidence(sourceId, "BI-G1-CH02", "38-41", "Kosakata huruf h")))
        q.add(createMCQ("BI-G1-CH02-Q09", "BO-3", "LO-BI2-TP01", Difficulty.EASY, "Alat minum kecil yang diawali suku kata 'ca-' adalah...", listOf("Cangkir", "Celana", "Handuk", "Cermin"), 0, "Cangkir diawali suku kata ca-.", SourceEvidence(sourceId, "BI-G1-CH02", "42-47", "Kosakata suku kata ca-")))
        q.add(createMCQ("BI-G1-CH02-Q10", "BO-3", "LO-BI2-TP01", Difficulty.EASY, "Tokoh yang belajar naik sepeda dalam cerita Bab 2 bernama...", listOf("Caca", "Boni", "Dilo", "Mimi"), 0, "Caca adalah tokoh utama cerita Caca Bisa.", SourceEvidence(sourceId, "BI-G1-CH02", "42-47", "Cerita Caca Bisa")))
        q.add(createMCQ("BI-G1-CH02-Q11", "BO-3", "LO-BI2-TP01", Difficulty.MEDIUM, "Mengapa kita tidak boleh bermain di jalan raya?", listOf("Karena banyak kendaraan lewat", "Karena jalan terlalu bersih", "Karena tidak ada rumput", "Karena jalan terlalu lebar"), 0, "Jalan raya berbahaya karena banyak mobil dan sepeda motor.", SourceEvidence(sourceId, "BI-G1-CH02", "33-42", "Bermain aman")))
        q.add(createMCQ("BI-G1-CH02-Q12", "BO-3", "LO-BI2-TP01", Difficulty.MEDIUM, "Tanda seru (!) digunakan dalam kalimat...", listOf("Perintah atau larangan", "Pertanyaan nama", "Kalimat berita santai", "Nama buah-buahan"), 0, "Tanda seru menunjukkan larangan, perintah, atau peringatan.", SourceEvidence(sourceId, "BI-G1-CH02", "35-37", "Kalimat larangan")))
        q.add(createMCQ("BI-G1-CH02-Q13", "BO-3", "LO-BI2-TP01", Difficulty.MEDIUM, "Kata 'hujan' diawali dengan suku kata...", listOf("hu", "ha", "ho", "he"), 0, "Kata 'hujan' diawali suku kata hu-.", SourceEvidence(sourceId, "BI-G1-CH02", "38-41", "Suku kata ha-hi-hu-he-ho")))
        q.add(createMCQ("BI-G1-CH02-Q14", "BO-3", "LO-BI2-TP01", Difficulty.MEDIUM, "Suku kata 'ci-' terdapat pada kata...", listOf("Cincin", "Cangkir", "Cokelat", "Cermin"), 0, "Kata 'cincin' diawali suku kata ci-.", SourceEvidence(sourceId, "BI-G1-CH02", "42-47", "Suku kata ca-ci-cu-ce-co")))
        q.add(createMCQ("BI-G1-CH02-Q15", "BO-3", "LO-BI2-TP01", Difficulty.MEDIUM, "Benda untuk mengeringkan badan diawali huruf h adalah...", listOf("Handuk", "Cermin", "Celana", "Cangkir"), 0, "Handuk diawali huruf H.", SourceEvidence(sourceId, "BI-G1-CH02", "38-41", "Kosakata huruf h")))
        q.add(createMCQ("BI-G1-CH02-Q16", "BO-3", "LO-BI2-TP01", Difficulty.MEDIUM, "Sebelum bermain di luar rumah, kita sebaiknya...", listOf("Berpamitan kepada orang tua", "Langsung lari keluar", "Mengunci pintu dari luar", "Menangis keras-keras"), 0, "Berpamitan penting agar orang tua tahu keberadaan kita.", SourceEvidence(sourceId, "BI-G1-CH02", "33-42", "Bermain aman")))
        q.add(createShortAnswer("BI-G1-CH02-Q17", "BO-3", "LO-BI2-TP01", Difficulty.MEDIUM, "Tuliskan suku kata pertama dari kata 'harimau'!", listOf("ha", "Ha", "HA"), "Kata 'harimau' diawali suku kata ha-.", SourceEvidence(sourceId, "BI-G1-CH02", "38-41", "Suku kata ha-hi-hu-he-ho")))
        q.add(createTraceLetter("BI-G1-CH02-Q18", "BO-3", "LO-BI2-TP01", Difficulty.HARD, "Tebalkan huruf H kecil pada lembar latihanmu.", "Latihan menulis huruf H/h.", SourceEvidence(sourceId, "BI-G1-CH02", "38-41", "Menulis huruf H")))
        q.add(createOralResponse("BI-G1-CH02-Q19", "BO-3", "LO-BI2-TP01", Difficulty.HARD, "Sebutkan dua tempat bermain yang aman di sekitar rumahmu!", "Menyebutkan contoh tempat bermain aman.", SourceEvidence(sourceId, "BI-G1-CH02", "42-42", "Berbicara tempat aman")))
        q.add(createMCQ("BI-G1-CH02-Q20", "BO-3", "LO-BI2-TP01", Difficulty.HARD, "Pasangan kata dan suku kata awal yang BENAR adalah...", listOf("Cangkir = ca-, Hidung = hi-", "Cangkir = cu-, Hidung = ha-", "Cangkir = co-, Hidung = hu-", "Cangkir = ce-, Hidung = he-"), 0, "Cangkir diawali ca-, Hidung diawali hi-.", SourceEvidence(sourceId, "BI-G1-CH02", "38-47", "Analisis suku kata")))
        // === CHAPTER 3 QUESTIONS (20 ITEMS) ===
        q.add(createMCQ("BI-G1-CH03-Q01", "BO-5", "LO-BI3-TP01", Difficulty.EASY, "Sebelum makan, kita harus mencuci tangan menggunakan...", listOf("Air mengalir dan sabun", "Minyak goreng", "Kecap manis", "Air garam"), 0, "Cuci tangan dengan air bersih mengalir dan sabun membunuh kuman.", SourceEvidence(sourceId, "BI-G1-CH03", "66-72", "Kebersihan diri")))
        q.add(createMCQ("BI-G1-CH03-Q02", "BO-5", "LO-BI3-TP01", Difficulty.EASY, "Makanan yang dihinggapi lalat adalah makanan yang...", listOf("Kotor", "Bersih", "Sehat", "Wangikan"), 0, "Lalat membawa kuman sehingga makanan menjadi kotor.", SourceEvidence(sourceId, "BI-G1-CH03", "76-77", "Makanan kotor dan lalat")))
        q.add(createMCQ("BI-G1-CH03-Q03", "BO-5", "LO-BI3-TP01", Difficulty.EASY, "Saat bersin atau pilek, kita menutup hidung menggunakan...", listOf("Siku bagian dalam atau tisu", "Tangan lalu salaman", "Tidak ditutup", "Baju teman"), 0, "Menutup dengan siku bagian dalam mencegah kuman menyebar.", SourceEvidence(sourceId, "BI-G1-CH03", "60-72", "Menutup mulut saat bersin")))
        q.add(createMCQ("BI-G1-CH03-Q04", "BO-5", "LO-BI3-TP01", Difficulty.EASY, "Kuman yang masuk ke dalam tubuh dapat membuat kita...", listOf("Sakit", "Sehat", "Kuat", "Tinggi"), 0, "Kuman adalah penyebab tubuh menjadi sakit.", SourceEvidence(sourceId, "BI-G1-CH03", "56-62", "Cerita Awas Kuman")))
        q.add(createMCQ("BI-G1-CH03-Q05", "BO-5", "LO-BI3-TP02", Difficulty.EASY, "Kata 'kuman' diawali dengan suku kata...", listOf("ku", "ka", "ke", "ko"), 0, "Kata 'kuman' diawali suku kata ku-.", SourceEvidence(sourceId, "BI-G1-CH03", "63-65", "Suku kata ka-ki-ku-ke-ko")))
        q.add(createMCQ("BI-G1-CH03-Q06", "BO-5", "LO-BI3-TP02", Difficulty.EASY, "Suku kata pertama dari kata 'kaki' adalah...", listOf("ka", "ki", "ku", "ke"), 0, "Kata 'kaki' diawali suku kata ka-.", SourceEvidence(sourceId, "BI-G1-CH03", "63-65", "Suku kata ka-ki-ku-ke-ko")))
        q.add(createMCQ("BI-G1-CH03-Q07", "BO-5", "LO-BI3-TP02", Difficulty.EASY, "Suku kata pertama dari kata 'kuda' adalah...", listOf("ku", "ka", "ko", "ki"), 0, "Kata 'kuda' diawali suku kata ku-.", SourceEvidence(sourceId, "BI-G1-CH03", "63-65", "Suku kata ka-ki-ku-ke-ko")))
        q.add(createMCQ("BI-G1-CH03-Q08", "BO-5", "LO-BI3-TP01", Difficulty.EASY, "Tokoh yang sedang bersin dan pilek dalam cerita Bab 3 bernama...", listOf("Dilo", "Boni", "Caca", "Gaga"), 0, "Dilo adalah tokoh yang sedang pilek dalam cerita Awas Kuman.", SourceEvidence(sourceId, "BI-G1-CH03", "57-60", "Cerita Awas Kuman")))
        q.add(createMCQ("BI-G1-CH03-Q09", "BO-5", "LO-BI3-TP02", Difficulty.EASY, "Hewan pemakan rumput berlari kencang diawali suku kata 'ku-' adalah...", listOf("Kuda", "Kucing", "Kera", "Kelinci"), 0, "Kuda diawali suku kata ku-.", SourceEvidence(sourceId, "BI-G1-CH03", "63-65", "Kosakata suku kata ku-")))
        q.add(createMCQ("BI-G1-CH03-Q10", "BO-5", "LO-BI3-TP02", Difficulty.EASY, "Benda mendinginkan udara diawali suku kata 'ki-' adalah...", listOf("Kipas", "Kaki", "Kopi", "Kuda"), 0, "Kipas diawali suku kata ki-.", SourceEvidence(sourceId, "BI-G1-CH03", "63-65", "Kosakata suku kata ki-")))
        q.add(createMCQ("BI-G1-CH03-Q11", "BO-5", "LO-BI3-TP01", Difficulty.MEDIUM, "Mengapa makanan kotor tidak boleh dimakan?", listOf("Mengandung kuman penyebab sakit perut", "Harganya terlalu mahal", "Rasanya terlalu manis", "Warnanya terlalu cerah"), 0, "Makanan kotor mengandung kuman yang menyebabkan sakit perut.", SourceEvidence(sourceId, "BI-G1-CH03", "76-77", "Pasar bersih dan kotor")))
        q.add(createMCQ("BI-G1-CH03-Q12", "BO-5", "LO-BI3-TP01", Difficulty.MEDIUM, "Langkah pertama cuci tangan yang benar adalah...", listOf("Membasahi tangan dengan air bersih mengalir", "Mengelap tangan kotor", "Mematikan keran", "Memakai kain lap basah"), 0, "Basahi tangan dengan air mengalir sebelum memakai sabun.", SourceEvidence(sourceId, "BI-G1-CH03", "66-72", "Petunjuk cuci tangan")))
        q.add(createMCQ("BI-G1-CH03-Q13", "BO-5", "LO-BI3-TP02", Difficulty.MEDIUM, "Kata 'kelinci' diawali dengan suku kata...", listOf("ke", "ka", "ki", "ku"), 0, "Kata 'kelinci' diawali suku kata ke-.", SourceEvidence(sourceId, "BI-G1-CH03", "63-65", "Suku kata ka-ki-ku-ke-ko")))
        q.add(createMCQ("BI-G1-CH03-Q14", "BO-5", "LO-BI3-TP02", Difficulty.MEDIUM, "Kata 'kopi' diawali dengan suku kata...", listOf("ko", "ku", "ke", "ka"), 0, "Kata 'kopi' diawali suku kata ko-.", SourceEvidence(sourceId, "BI-G1-CH03", "63-65", "Suku kata ka-ki-ku-ke-ko")))
        q.add(createMCQ("BI-G1-CH03-Q15", "BO-5", "LO-BI3-TP01", Difficulty.MEDIUM, "Kuman tidak dapat dilihat dengan mata telanjang karena ukurannya...", listOf("Sangat kecil", "Sangat besar", "Sangat tinggi", "Sangat berat"), 0, "Kuman berukuran sangat kecil sehingga tidak terlihat langsung.", SourceEvidence(sourceId, "BI-G1-CH03", "56-62", "Pengamatan kuman")))
        q.add(createMCQ("BI-G1-CH03-Q16", "BO-5", "LO-BI3-TP01", Difficulty.MEDIUM, "Ciri pasar yang bersih adalah...", listOf("Tidak ada sampah berserakan dan tidak bau", "Banyak lalat berterbangan", "Sampah menumpuk", "Genangan air hitam"), 0, "Pasar bersih bebas dari sampah berserakan dan lalat.", SourceEvidence(sourceId, "BI-G1-CH03", "76-77", "Pasar bersih dan kotor")))
        q.add(createShortAnswer("BI-G1-CH03-Q17", "BO-5", "LO-BI3-TP02", Difficulty.MEDIUM, "Tuliskan suku kata pertama dari kata 'kuman'!", listOf("ku", "Ku", "KU"), "Kata 'kuman' diawali suku kata ku-.", SourceEvidence(sourceId, "BI-G1-CH03", "63-65", "Suku kata ka-ki-ku-ke-ko")))
        q.add(createTraceLetter("BI-G1-CH03-Q18", "BO-5", "LO-BI3-TP02", Difficulty.HARD, "Tebalkan huruf K kapital pada lembar latihanmu.", "Latihan menulis huruf K/k.", SourceEvidence(sourceId, "BI-G1-CH03", "63-65", "Menulis huruf K")))
        q.add(createOralResponse("BI-G1-CH03-Q19", "BO-5", "LO-BI3-TP01", Difficulty.HARD, "Sebutkan dua waktu yang penting untuk mencuci tangan!", "Menyebutkan waktu penting cuci tangan.", SourceEvidence(sourceId, "BI-G1-CH03", "66-72", "Kebiasaan sehat")))
        q.add(createMCQ("BI-G1-CH03-Q20", "BO-5", "LO-BI3-TP02", Difficulty.HARD, "Urutan suku kata untuk membentuk kata 'K-A-K-I' adalah...", listOf("ka - ki", "ki - ka", "ku - ke", "ko - ka"), 0, "Kata 'kaki' dibentuk dari suku kata ka dan ki.", SourceEvidence(sourceId, "BI-G1-CH03", "63-65", "Penggabungan suku kata")))
        // === CHAPTER 4 QUESTIONS (20 ITEMS) ===
        q.add(createMCQ("BI-G1-CH04-Q01", "BO-7", "LO-BI4-TP01", Difficulty.EASY, "Gerakan menjauhkan benda dari tubuh kita disebut...", listOf("Mendorong", "Menarik", "Melompat", "Memutar"), 0, "Mendorong adalah menggerakkan benda menjauhi tubuh.", SourceEvidence(sourceId, "BI-G1-CH04", "102-103", "Gerak mendorong dan menarik")))
        q.add(createMCQ("BI-G1-CH04-Q02", "BO-7", "LO-BI4-TP01", Difficulty.EASY, "Gerakan mendekatkan benda ke tubuh kita disebut...", listOf("Menarik", "Mendorong", "Melempar", "Memukul"), 0, "Menarik adalah menggerakkan benda mendekati tubuh.", SourceEvidence(sourceId, "BI-G1-CH04", "102-103", "Gerak mendorong dan menarik")))
        q.add(createMCQ("BI-G1-CH04-Q03", "BO-7", "LO-BI4-TP01", Difficulty.EASY, "Hewan yang bergerak dengan cara melompat adalah...", listOf("Kelinci", "Ikan", "Ular", "Burung"), 0, "Kelinci berpindah tempat dengan cara melompat.", SourceEvidence(sourceId, "BI-G1-CH04", "92-93", "Gerak hewan")))
        q.add(createMCQ("BI-G1-CH04-Q04", "BO-7", "LO-BI4-TP01", Difficulty.EASY, "Hewan yang bergerak dengan cara berenang di air adalah...", listOf("Ikan", "Burung", "Kuda", "Kelinci"), 0, "Ikan berenang di dalam air.", SourceEvidence(sourceId, "BI-G1-CH04", "92-93", "Gerak hewan")))
        q.add(createMCQ("BI-G1-CH04-Q05", "BO-7", "LO-BI4-TP02", Difficulty.EASY, "Kata 'lalat' diawali dengan suku kata...", listOf("la", "li", "lu", "le"), 0, "Kata 'lalat' diawali suku kata la-.", SourceEvidence(sourceId, "BI-G1-CH04", "92-95", "Suku kata la-li-lu-le-lo")))
        q.add(createMCQ("BI-G1-CH04-Q06", "BO-7", "LO-BI4-TP02", Difficulty.EASY, "Suku kata pertama dari kata 'lilin' adalah...", listOf("li", "la", "le", "lo"), 0, "Kata 'lilin' diawali suku kata li-.", SourceEvidence(sourceId, "BI-G1-CH04", "92-95", "Suku kata la-li-lu-le-lo")))
        q.add(createMCQ("BI-G1-CH04-Q07", "BO-7", "LO-BI4-TP02", Difficulty.EASY, "Suku kata pertama dari kata 'lutut' adalah...", listOf("lu", "lo", "la", "li"), 0, "Kata 'lutut' diawali suku kata lu-.", SourceEvidence(sourceId, "BI-G1-CH04", "92-95", "Suku kata la-li-lu-le-lo")))
        q.add(createMCQ("BI-G1-CH04-Q08", "BO-7", "LO-BI4-TP01", Difficulty.EASY, "Permainan tradisional bersama teman dalam Bab 4 adalah...", listOf("Ular Naga", "Petak Sumpet", "Bakiak", "Egrang"), 0, "Permainan tradisional Bab 4 adalah Ular Naga.", SourceEvidence(sourceId, "BI-G1-CH04", "96-100", "Permainan Ular Naga")))
        q.add(createMCQ("BI-G1-CH04-Q09", "BO-7", "LO-BI4-TP01", Difficulty.EASY, "Burung bergerak berpindah di udara dengan cara...", listOf("Terbang", "Berenang", "Merayap", "Melompat"), 0, "Burung menggunakan sayap untuk terbang.", SourceEvidence(sourceId, "BI-G1-CH04", "92-93", "Gerak hewan")))
        q.add(createMCQ("BI-G1-CH04-Q10", "BO-7", "LO-BI4-TP02", Difficulty.EASY, "Bagian tubuh antara kepala dan dada diawali suku kata 'le-' adalah...", listOf("Leher", "Lutut", "Lengan", "Lidah"), 0, "Leher diawali suku kata le-.", SourceEvidence(sourceId, "BI-G1-CH04", "92-95", "Kosakata suku kata le-")))
        q.add(createMCQ("BI-G1-CH04-Q11", "BO-7", "LO-BI4-TP01", Difficulty.MEDIUM, "Saat memajukan gerobak ke depan, kita melakukan gerakan...", listOf("Mendorong", "Menarik", "Memutar", "Mengangkat"), 0, "Memajukan gerobak menjauhi tubuh adalah mendorong.", SourceEvidence(sourceId, "BI-G1-CH04", "102-103", "Aktivitas mendorong")))
        q.add(createMCQ("BI-G1-CH04-Q12", "BO-7", "LO-BI4-TP01", Difficulty.MEDIUM, "Saat menimba air dengan tali kerek, tangan kita melakukan gerakan...", listOf("Menarik", "Mendorong", "Mengocok", "Menebas"), 0, "Menimba air tali ditarik mendekati tubuh.", SourceEvidence(sourceId, "BI-G1-CH04", "102-103", "Aktivitas menarik")))
        q.add(createMCQ("BI-G1-CH04-Q13", "BO-7", "LO-BI4-TP02", Difficulty.MEDIUM, "Kata 'leher' diawali dengan suku kata...", listOf("le", "la", "li", "lo"), 0, "Kata 'leher' diawali suku kata le-.", SourceEvidence(sourceId, "BI-G1-CH04", "92-95", "Suku kata la-li-lu-le-lo")))
        q.add(createMCQ("BI-G1-CH04-Q14", "BO-7", "LO-BI4-TP02", Difficulty.MEDIUM, "Kata 'lomba' diawali dengan suku kata...", listOf("lo", "lu", "le", "la"), 0, "Kata 'lomba' diawali suku kata lo-.", SourceEvidence(sourceId, "BI-G1-CH04", "92-95", "Suku kata la-li-lu-le-lo")))
        q.add(createMCQ("BI-G1-CH04-Q15", "BO-7", "LO-BI4-TP01", Difficulty.MEDIUM, "Katak berpindah tempat dengan cara...", listOf("Melompat", "Terbang", "Merayap", "Berenang"), 0, "Katak berpindah tempat dengan cara melompat.", SourceEvidence(sourceId, "BI-G1-CH04", "92-93", "Gerak hewan")))
        q.add(createMCQ("BI-G1-CH04-Q16", "BO-7", "LO-BI4-TP01", Difficulty.MEDIUM, "Sikap yang baik saat bermain Ular Naga adalah...", listOf("Rukun dan tidak curang", "Marah jika terkejar", "Berebut tempat", "Mendorong teman"), 0, "Saat bermain kita harus rukun dan jujur.", SourceEvidence(sourceId, "BI-G1-CH04", "96-100", "Bermain Ular Naga")))
        q.add(createShortAnswer("BI-G1-CH04-Q17", "BO-7", "LO-BI4-TP02", Difficulty.MEDIUM, "Tuliskan suku kata pertama dari kata 'lagu'!", listOf("la", "La", "LA"), "Kata 'lagu' diawali suku kata la-.", SourceEvidence(sourceId, "BI-G1-CH04", "92-95", "Suku kata la-li-lu-le-lo")))
        q.add(createTraceLetter("BI-G1-CH04-Q18", "BO-7", "LO-BI4-TP02", Difficulty.HARD, "Tebalkan huruf L kecil pada lembar latihanmu.", "Latihan menulis huruf L/l.", SourceEvidence(sourceId, "BI-G1-CH04", "92-95", "Menulis huruf L")))
        q.add(createOralResponse("BI-G1-CH04-Q19", "BO-7", "LO-BI4-TP01", Difficulty.HARD, "Sebutkan satu contoh kegiatan di rumah yang menggunakan gerakan mendorong!", "Menyebutkan contoh gerak mendorong.", SourceEvidence(sourceId, "BI-G1-CH04", "102-103", "Aktivitas harian")))
        q.add(createMCQ("BI-G1-CH04-Q20", "BO-7", "LO-BI4-TP01", Difficulty.HARD, "Pasangan hewan dan cara geraknya yang BENAR adalah...", listOf("Kelinci = Melompat, Ikan = Berenang", "Kelinci = Terbang, Ikan = Melompat", "Kelinci = Berenang, Ikan = Terbang", "Kelinci = Merayap, Ikan = Terbang"), 0, "Kelinci melompat, Ikan berenang.", SourceEvidence(sourceId, "BI-G1-CH04", "92-93", "Klasifikasi gerak hewan")))
        // === CHAPTER 5 QUESTIONS (20 ITEMS) ===
        q.add(createMCQ("BI-G1-CH05-Q01", "BO-9", "LO-BI5-TP01", Difficulty.EASY, "Saat kita membutuhkan bantuan teman, kata ajaib yang diucapkan adalah...", listOf("Tolong", "Maaf", "Permisi", "Awas"), 0, "Kata 'tolong' diucapkan saat meminta bantuan.", SourceEvidence(sourceId, "BI-G1-CH05", "122-133", "Empat kata ajaib")))
        q.add(createMCQ("BI-G1-CH05-Q02", "BO-9", "LO-BI5-TP01", Difficulty.EASY, "Setelah menerima bantuan dari orang lain, kita mengucapkan...", listOf("Terima kasih", "Maaf", "Tolong", "Halo"), 0, "Kata 'terima kasih' diucapkan saat menerima bantuan/pemberian.", SourceEvidence(sourceId, "BI-G1-CH05", "122-133", "Empat kata ajaib")))
        q.add(createMCQ("BI-G1-CH05-Q03", "BO-9", "LO-BI5-TP01", Difficulty.EASY, "Jika kita tidak sengaja menyenggol teman, kita harus mengucapkan...", listOf("Maaf", "Terima kasih", "Permisi", "Tolong"), 0, "Kata 'maaf' diucapkan saat melakukan kesalahan.", SourceEvidence(sourceId, "BI-G1-CH05", "122-133", "Empat kata ajaib")))
        q.add(createMCQ("BI-G1-CH05-Q04", "BO-9", "LO-BI5-TP01", Difficulty.EASY, "Saat mau lewat di depan orang yang lebih tua, kata yang diucapkan adalah...", listOf("Permisi", "Tolong", "Maaf", "Terima kasih"), 0, "Kata 'permisi' diucapkan saat meminta izin lewat.", SourceEvidence(sourceId, "BI-G1-CH05", "122-133", "Empat kata ajaib")))
        q.add(createMCQ("BI-G1-CH05-Q05", "BO-9", "LO-BI5-TP02", Difficulty.EASY, "Tanda baca yang diletakkan di akhir kalimat berita adalah...", listOf("Titik (.)", "Tanya (?)", "Seru (!)", "Koma (,)"), 0, "Kalimat berita diakhiri dengan tanda titik (.).", SourceEvidence(sourceId, "BI-G1-CH05", "122-123", "Tanda titik")))
        q.add(createMCQ("BI-G1-CH05-Q06", "BO-9", "LO-BI5-TP03", Difficulty.EASY, "Kata 'mata' diawali dengan suku kata...", listOf("ma", "mi", "mu", "me"), 0, "Kata 'mata' diawali suku kata ma-.", SourceEvidence(sourceId, "BI-G1-CH05", "118-121", "Suku kata ma-mi-mu-me-mo")))
        q.add(createMCQ("BI-G1-CH05-Q07", "BO-9", "LO-BI5-TP03", Difficulty.EASY, "Suku kata pertama dari kata 'minum' adalah...", listOf("mi", "ma", "me", "mo"), 0, "Kata 'minum' diawali suku kata mi-.", SourceEvidence(sourceId, "BI-G1-CH05", "118-121", "Suku kata ma-mi-mu-me-mo")))
        q.add(createMCQ("BI-G1-CH05-Q08", "BO-9", "LO-BI5-TP03", Difficulty.EASY, "Tokoh anak perempuan yang pemalu dalam cerita Bab 5 bernama...", listOf("Mimi", "Boni", "Dilo", "Maya"), 0, "Mimi adalah tokoh pemalu dalam cerita Mimi dan Maya.", SourceEvidence(sourceId, "BI-G1-CH05", "111-117", "Cerita Mimi dan Maya")))
        q.add(createMCQ("BI-G1-CH05-Q09", "BO-9", "LO-BI5-TP03", Difficulty.EASY, "Benda tempat belajar di kelas diawali suku kata 'me-' adalah...", listOf("Meja", "Mobil", "Muka", "Mata"), 0, "Meja diawali suku kata me-.", SourceEvidence(sourceId, "BI-G1-CH05", "118-121", "Kosakata suku kata me-")))
        q.add(createMCQ("BI-G1-CH05-Q10", "BO-9", "LO-BI5-TP03", Difficulty.EASY, "Kendaraan roda empat yang diawali suku kata 'mo-' adalah...", listOf("Mobil", "Meja", "Mata", "Muka"), 0, "Mobil diawali suku kata mo-.", SourceEvidence(sourceId, "BI-G1-CH05", "118-121", "Kosakata suku kata mo-")))
        q.add(createMCQ("BI-G1-CH05-Q11", "BO-9", "LO-BI5-TP02", Difficulty.MEDIUM, "Kalimat 'Mimi membaca buku di perpustakaan' diakhiri dengan tanda...", listOf("Titik (.)", "Seru (!)", "Tanya (?)", "Koma (,)"), 0, "Kalimat berita diakhiri dengan tanda titik (.).", SourceEvidence(sourceId, "BI-G1-CH05", "122-123", "Penggunaan tanda titik")))
        q.add(createMCQ("BI-G1-CH05-Q12", "BO-9", "LO-BI5-TP01", Difficulty.MEDIUM, "Maya hendak meminjam pensil warna dari Mimi. Kalimat santunnya adalah...", listOf("Mimi, tolong pinjamkan pensil warnamu", "Mimi, berikan pensilmu sekarang!", "Ambil pensil tanpa izin", "Mimi, kamu pelit sekali!"), 0, "Meminta pinjam barang orang lain harus santun dengan kata tolong.", SourceEvidence(sourceId, "BI-G1-CH05", "123-133", "Penggunaan kata ajaib")))
        q.add(createMCQ("BI-G1-CH05-Q13", "BO-9", "LO-BI5-TP03", Difficulty.MEDIUM, "Kata 'muka' diawali dengan suku kata...", listOf("mu", "ma", "mi", "me"), 0, "Kata 'muka' diawali suku kata mu-.", SourceEvidence(sourceId, "BI-G1-CH05", "118-121", "Suku kata ma-mi-mu-me-mo")))
        q.add(createMCQ("BI-G1-CH05-Q14", "BO-9", "LO-BI5-TP01", Difficulty.MEDIUM, "Mengapa kita menggunakan kata-kata ajaib saat berbicara?", listOf("Agar terjalin hubungan yang sopan dan rukun", "Agar ditakuti teman", "Agar dipuji guru", "Agar mendapat hadiah"), 0, "Kata ajaib menjaga kesopanan dan kerukunan antar sesama.", SourceEvidence(sourceId, "BI-G1-CH05", "122-133", "Manfaat bahasa sopan")))
        q.add(createMCQ("BI-G1-CH05-Q15", "BO-9", "LO-BI5-TP01", Difficulty.MEDIUM, "Empat kata ajaib yang dipelajari dalam Bab 5 adalah...", listOf("Maaf, Tolong, Terima Kasih, Permisi", "Buka, Tutup, Tarik, Dorong", "Keras, Pelan, Tinggi, Rendah", "Atas, Bawah, Kiri, Kanan"), 0, "Empat kata ajaib kesopanan: Maaf, Tolong, Terima Kasih, Permisi.", SourceEvidence(sourceId, "BI-G1-CH05", "122-133", "Empat kata ajaib")))
        q.add(createMCQ("BI-G1-CH05-Q16", "BO-9", "LO-BI5-TP02", Difficulty.MEDIUM, "Manakah penulisan kalimat berita yang BENAR menggunakan tanda titik?", listOf("Boni bermain bola di lapangan.", "Boni bermain bola di lapangan!", "Boni bermain bola di lapangan?", "Boni bermain bola di lapangan,"), 0, "Kalimat berita diakhiri dengan tanda titik di akhir.", SourceEvidence(sourceId, "BI-G1-CH05", "122-123", "Penggunaan tanda titik")))
        q.add(createShortAnswer("BI-G1-CH05-Q17", "BO-9", "LO-BI5-TP03", Difficulty.MEDIUM, "Tuliskan suku kata pertama dari kata 'maaf'!", listOf("ma", "Ma", "MA"), "Kata 'maaf' diawali suku kata ma-.", SourceEvidence(sourceId, "BI-G1-CH05", "118-121", "Suku kata ma-mi-mu-me-mo")))
        q.add(createTraceLetter("BI-G1-CH05-Q18", "BO-9", "LO-BI5-TP03", Difficulty.HARD, "Tebalkan huruf M besar pada lembar latihanmu.", "Latihan menulis huruf M/m.", SourceEvidence(sourceId, "BI-G1-CH05", "118-121", "Menulis huruf M")))
        q.add(createOralResponse("BI-G1-CH05-Q19", "BO-9", "LO-BI5-TP01", Difficulty.HARD, "Ucapkan kalimat meminta tolong yang sopan kepada ibumu!", "Praktik ucapan meminta tolong.", SourceEvidence(sourceId, "BI-G1-CH05", "122-133", "Bahasa sosial sopan")))
        q.add(createMCQ("BI-G1-CH05-Q20", "BO-9", "LO-BI5-TP01", Difficulty.HARD, "Pasangan situasi dan kata ajaib yang BENAR adalah...", listOf("Menabrak teman = Maaf, Diberi kue = Terima kasih", "Menabrak teman = Terima kasih, Diberi kue = Tolong", "Menabrak teman = Permisi, Diberi kue = Maaf", "Menabrak teman = Tolong, Diberi kue = Permisi"), 0, "Menabrak = Maaf, Diberi kue = Terima kasih.", SourceEvidence(sourceId, "BI-G1-CH05", "122-133", "Penerapan kata ajaib")))
        // === CHAPTER 6 QUESTIONS (20 ITEMS) ===
        q.add(createMCQ("BI-G1-CH06-Q01", "BO-11", "LO-BI6-TP01", Difficulty.EASY, "Kiki adalah kelinci berbadan kecil, sedangkan Gaga adalah gajah berbadan...", listOf("Besar", "Tipis", "Pendek", "Kecil"), 0, "Gaga si gajah berbadan besar.", SourceEvidence(sourceId, "BI-G1-CH06", "141-149", "Cerita Kiki dan Gaga")))
        q.add(createMCQ("BI-G1-CH06-Q02", "BO-11", "LO-BI6-TP01", Difficulty.EASY, "Walaupun Kiki dan Gaga memiliki bentuk tubuh berbeda, mereka tetap...", listOf("Berteman rukun", "Membenci", "Tidak mau bermain", "Sering bertengkar"), 0, "Meskipun berbeda bentuk tubuh mereka berteman rukun.", SourceEvidence(sourceId, "BI-G1-CH06", "141-149", "Menghargai perbedaan")))
        q.add(createMCQ("BI-G1-CH06-Q03", "BO-11", "LO-BI6-TP01", Difficulty.EASY, "Kata 'gajah' diawali dengan suku kata...", listOf("ga", "gi", "gu", "ge"), 0, "Kata 'gajah' diawali suku kata ga-.", SourceEvidence(sourceId, "BI-G1-CH06", "150-153", "Suku kata ga-gi-gu-ge-go")))
        q.add(createMCQ("BI-G1-CH06-Q04", "BO-11", "LO-BI6-TP01", Difficulty.EASY, "Suku kata pertama dari kata 'gigi' adalah...", listOf("gi", "ga", "go", "gu"), 0, "Kata 'gigi' diawali suku kata gi-.", SourceEvidence(sourceId, "BI-G1-CH06", "150-153", "Suku kata ga-gi-gu-ge-go")))
        q.add(createMCQ("BI-G1-CH06-Q05", "BO-11", "LO-BI6-TP01", Difficulty.EASY, "Suku kata pertama dari kata 'gula' adalah...", listOf("gu", "ge", "ga", "gi"), 0, "Kata 'gula' diawali suku kata gu-.", SourceEvidence(sourceId, "BI-G1-CH06", "150-153", "Suku kata ga-gi-gu-ge-go")))
        q.add(createMCQ("BI-G1-CH06-Q06", "BO-11", "LO-BI6-TP01", Difficulty.EASY, "Bahan manis untuk teh diawali suku kata 'gu-' adalah...", listOf("Gula", "Garam", "Gurita", "Gajah"), 0, "Gula diawali suku kata gu-.", SourceEvidence(sourceId, "BI-G1-CH06", "150-153", "Kosakata suku kata gu-")))
        q.add(createMCQ("BI-G1-CH06-Q07", "BO-11", "LO-BI6-TP01", Difficulty.EASY, "Hewan besar pemakan pisang diawali suku kata 'go-' adalah...", listOf("Gorila", "Gajah", "Garuda", "Gunting"), 0, "Gorila diawali suku kata go-.", SourceEvidence(sourceId, "BI-G1-CH06", "150-153", "Kosakata suku kata go-")))
        q.add(createMCQ("BI-G1-CH08", "BO-11", "LO-BI6-TP02", Difficulty.EASY, "Di taman ada 2 anak berkacamata dan 3 anak tidak berkacamata. Berapa anak yang berkacamata?", listOf("2", "3", "5", "4"), 0, "Jumlah anak berkacamata adalah 2.", SourceEvidence(sourceId, "BI-G1-CH06", "155-157", "Menghitung ciri fisik")))
        q.add(createMCQ("BI-G1-CH06-Q09", "BO-11", "LO-BI6-TP01", Difficulty.EASY, "Tokoh Gaga dalam cerita Bab 6 adalah hewan...", listOf("Gajah", "Kelinci", "Kucing", "Kuda"), 0, "Gaga adalah gajah besar yang ramah.", SourceEvidence(sourceId, "BI-G1-CH06", "141-149", "Cerita Kiki dan Gaga")))
        q.add(createMCQ("BI-G1-CH06-Q10", "BO-11", "LO-BI6-TP01", Difficulty.EASY, "Tokoh Kiki dalam cerita Bab 6 adalah hewan...", listOf("Kelinci", "Gajah", "Burung", "Kucing"), 0, "Kiki adalah kelinci kecil yang lincah.", SourceEvidence(sourceId, "BI-G1-CH06", "141-149", "Cerita Kiki dan Gaga")))
        q.add(createMCQ("BI-G1-CH06-Q11", "BO-11", "LO-BI6-TP01", Difficulty.MEDIUM, "Kata 'gelas' diawali dengan suku kata...", listOf("ge", "ga", "gi", "go"), 0, "Kata 'gelas' diawali suku kata ge-.", SourceEvidence(sourceId, "BI-G1-CH06", "150-153", "Suku kata ga-gi-gu-ge-go")))
        q.add(createMCQ("BI-G1-CH06-Q12", "BO-11", "LO-BI6-TP01", Difficulty.MEDIUM, "Mengapa kita harus menghargai perbedaan teman di kelas?", listOf("Karena setiap anak unik dan istimewa", "Agar bisa bermusuhan", "Agar semua terlihat sama", "Agar suasana sepi"), 0, "Setiap anak ciptaan Tuhan memiliki keunikan dan keistimewaan.", SourceEvidence(sourceId, "BI-G1-CH06", "148-149", "Menghargai keberagaman")))
        q.add(createMCQ("BI-G1-CH06-Q13", "BO-11", "LO-BI6-TP02", Difficulty.MEDIUM, "Di kelas ada 4 anak berambut lurus dan 3 anak berambut keriting. Berapa jumlah seluruh anak?", listOf("7", "4", "3", "5"), 0, "4 ditambah 3 sama dengan 7 anak.", SourceEvidence(sourceId, "BI-G1-CH06", "155-157", "Menghitung jumlah benda")))
        q.add(createMCQ("BI-G1-CH06-Q14", "BO-11", "LO-BI6-TP01", Difficulty.MEDIUM, "Kalimat 'Gaga gajah gembira' semua katanya diawali huruf...", listOf("G", "K", "B", "M"), 0, "Gaga, gajah, dan gembira semuanya diawali huruf G.", SourceEvidence(sourceId, "BI-G1-CH06", "154-154", "Membaca kalimat huruf G")))
        q.add(createMCQ("BI-G1-CH06-Q15", "BO-11", "LO-BI6-TP01", Difficulty.MEDIUM, "Ciri fisik Gaga yang berbeda dari Kiki adalah...", listOf("Badannya besar dan bertelinga lebar", "Berbulu putih halus", "Lincah melompat", "Memiliki belalai kecil"), 0, "Gaga gajah berbadan besar bertelinga lebar.", SourceEvidence(sourceId, "BI-G1-CH06", "141-149", "Mengamati ciri fisik")))
        q.add(createMCQ("BI-G1-CH06-Q16", "BO-11", "LO-BI6-TP01", Difficulty.MEDIUM, "Melihat teman memakai kacamata, sikap kita adalah...", listOf("Menghormati dan tidak mengejek", "Mentertawakan", "Mengejek", "Menjauhi"), 0, "Kita tidak boleh mengejek perbedaan teman.", SourceEvidence(sourceId, "BI-G1-CH06", "148-149", "Sikap terpuji")))
        q.add(createShortAnswer("BI-G1-CH06-Q17", "BO-11", "LO-BI6-TP01", Difficulty.MEDIUM, "Tuliskan suku kata pertama dari kata 'gajah'!", listOf("ga", "Ga", "GA"), "Kata 'gajah' diawali suku kata ga-.", SourceEvidence(sourceId, "BI-G1-CH06", "150-153", "Suku kata ga-gi-gu-ge-go")))
        q.add(createTraceLetter("BI-G1-CH06-Q18", "BO-11", "LO-BI6-TP01", Difficulty.HARD, "Tebalkan huruf G besar pada lembar latihanmu.", "Latihan menulis huruf G/g.", SourceEvidence(sourceId, "BI-G1-CH06", "150-153", "Menulis huruf G")))
        q.add(createOralResponse("BI-G1-CH06-Q19", "BO-11", "LO-BI6-TP01", Difficulty.HARD, "Ceritakan secara singkat satu perbedaan fisik antara kamu dan temanmu!", "Menjelaskan perbedaan fisik dengan santun.", SourceEvidence(sourceId, "BI-G1-CH06", "148-149", "Berbicara tentang perbedaan")))
        q.add(createMCQ("BI-G1-CH06-Q20", "BO-11", "LO-BI6-TP01", Difficulty.HARD, "Manakah deret kata yang semuanya diawali keluarga huruf G?", listOf("Gajah, Gigi, Gula, Gelas, Gorila", "Kucing, Kuda, Kuman, Kaki, Kipas", "Boni, Bola, Batu, Baju, Bebek", "Mimi, Mata, Meja, Mobil, Muka"), 0, "Semua kata diawali keluarga huruf G (ga, gi, gu, ge, go).", SourceEvidence(sourceId, "BI-G1-CH06", "150-153", "Analisis kata huruf G")))
        // === CHAPTER 7 QUESTIONS (20 ITEMS) ===
        q.add(createMCQ("BI-G1-CH07-Q01", "BO-13", "LO-BI7-TP01", Difficulty.EASY, "Hal yang harus dipenuhi untuk bertahan hidup sehat disebut...", listOf("Kebutuhan", "Keinginan", "Mainan", "Hadiah"), 0, "Kebutuhan adalah barang penting untuk hidup sehat.", SourceEvidence(sourceId, "BI-G1-CH07", "179-181", "Kebutuhan dan keinginan")))
        q.add(createMCQ("BI-G1-CH07-Q02", "BO-13", "LO-BI7-TP01", Difficulty.EASY, "Contoh kebutuhan pokok anak sekolah adalah...", listOf("Makanan sehat dan seragam", "Mobil balap mainan", "Robot mahal", "Boneka besar"), 0, "Makanan sehat dan seragam sekolah adalah kebutuhan utama.", SourceEvidence(sourceId, "BI-G1-CH07", "179-181", "Contoh kebutuhan")))
        q.add(createMCQ("BI-G1-CH07-Q03", "BO-13", "LO-BI7-TP01", Difficulty.EASY, "Alat pembayaran sah saat membeli barang adalah...", listOf("Uang", "Batu", "Daun", "Kertas biasa"), 0, "Uang adalah alat pembayar sah saat berbelanja.", SourceEvidence(sourceId, "BI-G1-CH07", "182-189", "Mengenal uang")))
        q.add(createMCQ("BI-G1-CH07-Q04", "BO-13", "LO-BI7-TP01", Difficulty.EASY, "Uang keras berbentuk bulat lingkaran disebut...", listOf("Uang logam", "Uang kertas", "Cek", "Kartu mainan"), 0, "Uang dari bahan logam berbentuk koin bundar.", SourceEvidence(sourceId, "BI-G1-CH07", "182-189", "Uang logam")))
        q.add(createMCQ("BI-G1-CH07-Q05", "BO-13", "LO-BI7-TP01", Difficulty.EASY, "Uang berbentuk lembaran tipis disebut...", listOf("Uang kertas", "Uang logam", "Uang koin", "Karcis"), 0, "Uang berbentuk lembaran terbuat dari bahan kertas.", SourceEvidence(sourceId, "BI-G1-CH07", "182-189", "Uang kertas")))
        q.add(createMCQ("BI-G1-CH07-Q06", "BO-13", "LO-BI7-TP01", Difficulty.EASY, "Tempat menyimpan sisa uang saku agar aman adalah...", listOf("Celengan atau tabungan", "Di jalanan", "Di bawah keset", "Di dalam selokan"), 0, "Celengan adalah tempat aman menabung uang saku.", SourceEvidence(sourceId, "BI-G1-CH07", "182-194", "Menabung uang")))
        q.add(createMCQ("BI-G1-CH07-Q07", "BO-13", "LO-BI7-TP02", Difficulty.EASY, "Tempat bertemunya penjual dan pembeli barang adalah...", listOf("Pasar", "Lapangan bola", "Kolam renang", "Stasiun"), 0, "Pasar adalah tempat jual beli barang kebutuhan.", SourceEvidence(sourceId, "BI-G1-CH07", "166-174", "Kosakata pasar")))
        q.add(createMCQ("BI-G1-CH07-Q08", "BO-13", "LO-BI7-TP02", Difficulty.EASY, "Tokoh anak laki-laki yang pergi ke pasar dalam Bab 7 bernama...", listOf("Bimo", "Boni", "Dilo", "Bayu"), 0, "Bimo pergi bersama Ayah ke pasar.", SourceEvidence(sourceId, "BI-G1-CH07", "167-174", "Cerita Bimo di pasar")))
        q.add(createMCQ("BI-G1-CH07-Q09", "BO-13", "LO-BI7-TP01", Difficulty.EASY, "Mainan robot baru termasuk dalam kategori...", listOf("Keinginan", "Kebutuhan", "Kewajiban", "Kutipan"), 0, "Mainan baru adalah contoh keinginan yang bisa ditunda.", SourceEvidence(sourceId, "BI-G1-CH07", "179-181", "Contoh keinginan")))
        q.add(createMCQ("BI-G1-CH07-Q10", "BO-13", "LO-BI7-TP01", Difficulty.EASY, "Air minum bersih untuk mengobati haus adalah...", listOf("Kebutuhan", "Keinginan", "Hadiah", "Hobi"), 0, "Air minum adalah kebutuhan pokok agar tidak dehidrasi.", SourceEvidence(sourceId, "BI-G1-CH07", "179-181", "Kebutuhan pokok")))
        q.add(createMCQ("BI-G1-CH07-Q11", "BO-13", "LO-BI7-TP01", Difficulty.MEDIUM, "Mengapa kita mendahulukan kebutuhan daripada keinginan?", listOf("Agar uang hemat dan hal penting terpenuhi", "Agar bisa pamer", "Agar celengan kosong", "Agar dipuji pedagang"), 0, "Kebutuhan harus didahulukan agar hidup sehat dan teratur.", SourceEvidence(sourceId, "BI-G1-CH07", "179-181", "Sikap bijak keuangan")))
        q.add(createMCQ("BI-G1-CH07-Q12", "BO-13", "LO-BI7-TP01", Difficulty.MEDIUM, "Ciri-ciri uang logam adalah...", listOf("Berbentuk bulat keras dan gemerincing", "Berbentuk lembaran tipis robek", "Terbuat dari kain", "Berbentuk persegi panjang kain"), 0, "Uang logam keras, berbentuk bulat koin, berdenting.", SourceEvidence(sourceId, "BI-G1-CH07", "182-189", "Ciri uang logam")))
        q.add(createMCQ("BI-G1-CH07-Q13", "BO-13", "LO-BI7-TP01", Difficulty.MEDIUM, "Bimo punya uang. Ia ingin buku tulis dan mainan. Jika hanya cukup satu, yang dibeli adalah...", listOf("Buku tulis untuk belajar", "Mainan robot", "Dibuang", "Beli permen saja"), 0, "Buku tulis adalah kebutuhan belajar yang harus didahulukan.", SourceEvidence(sourceId, "BI-G1-CH07", "179-181", "Pilihan bijak")))
        q.add(createMCQ("BI-G1-CH07-Q14", "BO-13", "LO-BI7-TP02", Difficulty.MEDIUM, "Kata 'uang' terdiri dari dua suku kata yaitu...", listOf("u - ang", "ua - ng", "un - ag", "u - a - n - g"), 0, "Kata 'uang' dieja u dan ang.", SourceEvidence(sourceId, "BI-G1-CH07", "175-179", "Mengeja kata uang")))
        q.add(createMCQ("BI-G1-CH07-Q15", "BO-13", "LO-BI7-TP01", Difficulty.MEDIUM, "Menyisihkan sebagian uang saku setiap hari disebut...", listOf("Menabung", "Membuang", "Meminta", "Menghamburkan"), 0, "Menabung adalah menyimpan sebagian uang saku.", SourceEvidence(sourceId, "BI-G1-CH07", "182-194", "Mengenal menabung")))
        q.add(createMCQ("BI-G1-CH07-Q16", "BO-13", "LO-BI7-TP01", Difficulty.MEDIUM, "Sayuran segar dan buah di pasar tergolong barang...", listOf("Kebutuhan makanan", "Mainan koleksi", "Hiasan dinding", "Alat peraga"), 0, "Sayur dan buah adalah makanan pokok kebutuhan hidup.", SourceEvidence(sourceId, "BI-G1-CH07", "179-181", "Kebutuhan makanan")))
        q.add(createShortAnswer("BI-G1-CH07-Q17", "BO-13", "LO-BI7-TP02", Difficulty.MEDIUM, "Tuliskan kata tempat menabung uang koin di rumah!", listOf("celengan", "Celengan", "CELENGAN"), "Celengan adalah wadah menabung koin di rumah.", SourceEvidence(sourceId, "BI-G1-CH07", "182-194", "Menulis kata celengan")))
        q.add(createTraceLetter("BI-G1-CH07-Q18", "BO-13", "LO-BI7-TP02", Difficulty.HARD, "Tebalkan huruf U besar pada lembar latihanmu.", "Latihan menulis huruf U/u.", SourceEvidence(sourceId, "BI-G1-CH07", "175-179", "Menulis huruf U")))
        q.add(createOralResponse("BI-G1-CH07-Q19", "BO-13", "LO-BI7-TP01", Difficulty.HARD, "Sebutkan satu barang kebutuhanmu dan satu barang keinginanmu!", "Menyebutkan kebutuhan dan keinginan.", SourceEvidence(sourceId, "BI-G1-CH07", "179-181", "Berbicara kebutuhan/keinginan")))
        q.add(createMCQ("BI-G1-CH07-Q20", "BO-13", "LO-BI7-TP01", Difficulty.HARD, "Kelompok barang yang SELURUHNYA merupakan KEBUTUHAN adalah...", listOf("Nasi, Air minum, Pakaian sekolah", "Mainan robot, Permen, Ice cream", "Mobil balap, Es lilin, Komik", "Video game, Permen karet, Cokelat"), 0, "Nasi, air minum, dan pakaian sekolah semuanya kebutuhan.", SourceEvidence(sourceId, "BI-G1-CH07", "179-181", "Klasifikasi kebutuhan")))
        // === CHAPTER 8 QUESTIONS (20 ITEMS) ===
        q.add(createMCQ("BI-G1-CH08-Q01", "BO-15", "LO-BI8-TP01", Difficulty.EASY, "Posisi burung yang terbang di udara berada di...", listOf("Atas", "Bawah", "Dalam", "Luar"), 0, "Terbang di udara menunjukkan posisi atas.", SourceEvidence(sourceId, "BI-G1-CH08", "199-201", "Kata posisi atas")))
        q.add(createMCQ("BI-G1-CH08-Q02", "BO-15", "LO-BI8-TP01", Difficulty.EASY, "Posisi sepatu di bawah lantai meja terletak di...", listOf("Bawah", "Atas", "Luar", "Dalam"), 0, "Sepatu di lantai dekat kaki meja berada di posisi bawah.", SourceEvidence(sourceId, "BI-G1-CH08", "199-201", "Kata posisi bawah")))
        q.add(createMCQ("BI-G1-CH08-Q03", "BO-15", "LO-BI8-TP01", Difficulty.EASY, "Tangan yang biasanya digunakan untuk makan sopan adalah tangan...", listOf("Kanan", "Kiri", "Belakang", "Depan"), 0, "Makan dengan tangan kanan adalah cerminan sopan santun.", SourceEvidence(sourceId, "BI-G1-CH08", "196-198", "Arah kanan dan kiri")))
        q.add(createMCQ("BI-G1-CH08-Q04", "BO-15", "LO-BI8-TP02", Difficulty.EASY, "Gambar denah jalan dan petunjuk lokasi tempat disebut...", listOf("Peta", "Foto", "Lukisan", "Cermin"), 0, "Peta adalah gambaran petunjuk lokasi tempat.", SourceEvidence(sourceId, "BI-G1-CH08", "196-198", "Mengenal peta denah")))
        q.add(createMCQ("BI-G1-CH08-Q05", "BO-15", "LO-BI8-TP02", Difficulty.EASY, "Petugas berseragam yang menjaga lalu lintas di jalan adalah...", listOf("Polisi", "Petani", "Nelayan", "Koki"), 0, "Polisi lalu lintas menjaga keamanan jalan raya.", SourceEvidence(sourceId, "BI-G1-CH08", "202-217", "Petugas berseragam")))
        q.add(createMCQ("BI-G1-CH08-Q06", "BO-15", "LO-BI8-TP02", Difficulty.EASY, "Petugas yang membantu memadamkan kebakaran adalah...", listOf("Pemadam kebakaran", "Dokter", "Guru", "Pilot"), 0, "Petugas pemadam memadamkan kobaran api.", SourceEvidence(sourceId, "BI-G1-CH08", "202-217", "Petugas pemadam")))
        q.add(createMCQ("BI-G1-CH08-Q07", "BO-15", "LO-BI8-TP02", Difficulty.EASY, "Petugas yang mengobati orang sakit di rumah sakit adalah...", listOf("Dokter", "Satpam", "Polisi", "Petani"), 0, "Dokter memeriksa dan mengobati pasien sakit.", SourceEvidence(sourceId, "BI-G1-CH08", "202-217", "Petugas dokter")))
        q.add(createMCQ("BI-G1-CH08-Q08", "BO-15", "LO-BI8-TP02", Difficulty.EASY, "Jika tersesat di tempat umum, sebaiknya meminta bantuan kepada...", listOf("Petugas berseragam atau satpam", "Orang asing tidak dikenal", "Anak kecil lain", "Pedagang keliling"), 0, "Petugas berseragam dan satpam aman dimintai bantuan.", SourceEvidence(sourceId, "BI-G1-CH08", "213-217", "Keselamatan diri")))
        q.add(createMCQ("BI-G1-CH08-Q09", "BO-15", "LO-BI8-TP02", Difficulty.EASY, "Tokoh anak dalam Bab 8 yang menunjukkan rumahnya bernama...", listOf("Bayu", "Boni", "Dilo", "Bimo"), 0, "Bayu adalah tokoh dalam denah rumah Bab 8.", SourceEvidence(sourceId, "BI-G1-CH08", "196-198", "Cerita Rumah Bayu")))
        q.add(createMCQ("BI-G1-CH08-Q10", "BO-15", "LO-BI8-TP01", Difficulty.EASY, "Pensil yang dimasukkan ke dalam kotak pensil berada di posisi...", listOf("Dalam", "Luar", "Atas", "Bawah"), 0, "Di dalam wadah berarti posisi dalam.", SourceEvidence(sourceId, "BI-G1-CH08", "199-201", "Kata posisi dalam")))
        q.add(createMCQ("BI-G1-CH08-Q11", "BO-15", "LO-BI8-TP01", Difficulty.MEDIUM, "Lawan kata dari 'kanan' adalah...", listOf("Kiri", "Atas", "Depan", "Bawah"), 0, "Kanan berlawanan dengan kiri.", SourceEvidence(sourceId, "BI-G1-CH08", "196-198", "Arah kanan dan kiri")))
        q.add(createMCQ("BI-G1-CH08-Q12", "BO-15", "LO-BI8-TP01", Difficulty.MEDIUM, "Lawan kata dari 'atas' adalah...", listOf("Bawah", "Dalam", "Kanan", "Depan"), 0, "Atas berlawanan dengan bawah.", SourceEvidence(sourceId, "BI-G1-CH08", "199-201", "Kata posisi atas bawah")))
        q.add(createMCQ("BI-G1-CH08-Q13", "BO-15", "LO-BI8-TP02", Difficulty.MEDIUM, "Mengapa kita TIDAK BOLEH ikut dengan orang asing yang tidak dikenal?", listOf("Demi keselamatan diri dari bahaya", "Karena orang asing galak", "Karena sekolah tutup", "Karena tidak ada sepeda"), 0, "Ikut orang asing berbahaya bagi keselamatan diri.", SourceEvidence(sourceId, "BI-G1-CH08", "213-217", "Menjaga keselamatan diri")))
        q.add(createMCQ("BI-G1-CH08-Q14", "BO-15", "LO-BI8-TP02", Difficulty.MEDIUM, "Petugas berseragam yang menjaga pos gerbang sekolah adalah...", listOf("Satpam", "Dokter", "Koki", "Petani"), 0, "Satpam bertugas menjaga keamanan pintu pos gerbang.", SourceEvidence(sourceId, "BI-G1-CH08", "202-217", "Petugas satpam")))
        q.add(createMCQ("BI-G1-CH08-Q15", "BO-15", "LO-BI8-TP01", Difficulty.MEDIUM, "Kucing tidur di bawah meja. Kata petunjuk letaknya adalah...", listOf("Bawah", "Luar", "Kanan", "Atas"), 0, "Kata 'bawah' menunjukkan posisi di dasar meja.", SourceEvidence(sourceId, "BI-G1-CH08", "199-201", "Penggunaan kata posisi")))
        q.add(createMCQ("BI-G1-CH08-Q16", "BO-15", "LO-BI8-TP02", Difficulty.MEDIUM, "Jika belum dijemput saat pulang sekolah, tempat menunggu aman di...", listOf("Area sekolah bersama guru / satpam", "Pinggir jalan raya sendirian", "Toko di luar", "Hutan dekat sekolah"), 0, "Menunggu di dalam sekolah bersama guru/satpam paling aman.", SourceEvidence(sourceId, "BI-G1-CH08", "213-217", "Keselamatan di sekolah")))
        q.add(createShortAnswer("BI-G1-CH08-Q17", "BO-15", "LO-BI8-TP01", Difficulty.MEDIUM, "Tuliskan lawan kata dari 'luar'!", listOf("dalam", "Dalam", "DALAM"), "Lawan kata dari luar adalah dalam.", SourceEvidence(sourceId, "BI-G1-CH08", "199-201", "Kata posisi dalam luar")))
        q.add(createTraceLetter("BI-G1-CH08-Q18", "BO-15", "LO-BI8-TP02", Difficulty.HARD, "Tebalkan huruf P besar pada lembar latihanmu.", "Latihan menulis huruf P/p.", SourceEvidence(sourceId, "BI-G1-CH08", "196-198", "Menulis huruf P")))
        q.add(createOralResponse("BI-G1-CH08-Q19", "BO-15", "LO-BI8-TP02", Difficulty.HARD, "Ucapkan apa yang akan kamu lakukan jika tersesat di tempat umum!", "Menjelaskan tindakan keselamatan diri.", SourceEvidence(sourceId, "BI-G1-CH08", "213-217", "Berbicara keselamatan")))
        q.add(createMCQ("BI-G1-CH08-Q20", "BO-15", "LO-BI8-TP02", Difficulty.HARD, "Pasangan petugas berseragam dan tugasnya yang BENAR adalah...", listOf("Polisi = Menjaga jalan, Dokter = Mengobati pasien", "Polisi = Mengobati pasien, Dokter = Memadamkan api", "Pemadam = Menjaga pos satpam, Polisi = Mengajar kelas", "Satpam = Mengobati pasien, Koki = Menjaga jalan"), 0, "Polisi menjaga jalan, Dokter mengobati pasien.", SourceEvidence(sourceId, "BI-G1-CH08", "202-217", "Tugas pekerja berseragam")))

        dao.insertQuestions(q)
        println("PHASE 6 DEBUG - SEEDING 160 CANONICAL QUESTIONS FINISHED")
    }

    override suspend fun getQuestionsForBlueprint(blueprintId: String): List<Question> {
        seedInitialData()

        val questionEntities = dao.getQuestionsForBlueprint(blueprintId)
        return QuestionMapper().mapAndValidate(questionEntities).validQuestions
    }

    private fun createMCQ(
        id: String,
        blueprintObjectiveId: String,
        objId: String,
        difficulty: Difficulty,
        text: String,
        opts: List<String>,
        correctIdx: Int,
        expText: String,
        ev: SourceEvidence
    ): QuestionEntity {
        val optionsJson = opts.joinToString(prefix = "[\"", separator = "\",\"", postfix = "\"]")
        val ruleData = "{\"options\": $optionsJson, \"correctIndex\": $correctIdx}"
        return QuestionEntity(
            id,
            blueprintObjectiveId,
            objId,
            ValidationStatus.VALIDATED,
            QuestionType.MULTIPLE_CHOICE,
            Representation.TEXT,
            difficulty,
            DisplayContent("Latihan", text, null),
            ruleData,
            DisplayContent("Penjelasan", expText, null),
            ev
        )
    }

    private fun createShortAnswer(
        id: String,
        blueprintObjectiveId: String,
        objId: String,
        difficulty: Difficulty,
        text: String,
        accepted: List<String>,
        expText: String,
        ev: SourceEvidence
    ): QuestionEntity {
        val acceptedJson = accepted.joinToString(prefix = "[\"", separator = "\",\"", postfix = "\"]")
        val ruleData = "{\"accepted\": $acceptedJson}"
        return QuestionEntity(
            id,
            blueprintObjectiveId,
            objId,
            ValidationStatus.VALIDATED,
            QuestionType.SHORT_ANSWER,
            Representation.TEXT,
            difficulty,
            DisplayContent("Latihan", text, null),
            ruleData,
            DisplayContent("Penjelasan", expText, null),
            ev
        )
    }

    private fun createTraceLetter(
        id: String,
        blueprintObjectiveId: String,
        objId: String,
        difficulty: Difficulty,
        text: String,
        expText: String,
        ev: SourceEvidence
    ): QuestionEntity {
        return QuestionEntity(
            id,
            blueprintObjectiveId,
            objId,
            ValidationStatus.VALIDATED,
            QuestionType.TRACE_LETTER,
            Representation.TEXT,
            difficulty,
            DisplayContent("Latihan Menulis", text, null),
            "{}",
            DisplayContent("Penjelasan", expText, null),
            ev
        )
    }

    private fun createOralResponse(
        id: String,
        blueprintObjectiveId: String,
        objId: String,
        difficulty: Difficulty,
        text: String,
        expText: String,
        ev: SourceEvidence
    ): QuestionEntity {
        return QuestionEntity(
            id,
            blueprintObjectiveId,
            objId,
            ValidationStatus.VALIDATED,
            QuestionType.ORAL_RESPONSE,
            Representation.TEXT,
            difficulty,
            DisplayContent("Latihan Berbicara", text, null),
            "{}",
            DisplayContent("Penjelasan", expText, null),
            ev
        )
    }

    override suspend fun saveQuizAttemptAndResult(
        blueprintId: String,
        attemptId: String,
        answers: Map<String, AnswerData>,
        result: LearningResult
    ) {
        resultCache[attemptId] = result
        println("Quiz Finished! Attempt: $attemptId, Score: ${result.overallScorePercentage}%")
    }

    fun getLearningResult(attemptId: String): LearningResult? {
        return resultCache[attemptId]
    }

    suspend fun getBookSource(sourceId: String): BookSourceEntity? {
        return dao.getBookSource(sourceId)
    }

    suspend fun getChapterById(chapterId: String): ChapterEntity? {
        return dao.getChapterById(chapterId)
    }
}
