package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.UUID

class Repository(private val db: AppDatabase) {

  val approvedTestimonials: Flow<List<Testimonial>> = db.testimonialDao().getApprovedTestimonials()
  val pendingTestimonials: Flow<List<Testimonial>> = db.testimonialDao().getPendingTestimonials()
  val allAdvicePosts: Flow<List<AdvicePost>> = db.advicePostDao().getAllAdvicePosts()
  val availableVolunteers: Flow<List<Volunteer>> = db.volunteerDao().getAvailableVolunteers()
  val allVolunteers: Flow<List<Volunteer>> = db.volunteerDao().getAllVolunteers()
  val allApplications: Flow<List<VolunteerApplication>> = db.volunteerApplicationDao().getAllApplications()

  suspend fun insertTestimonial(testimonial: Testimonial) = withContext(Dispatchers.IO) {
    db.testimonialDao().insertTestimonial(testimonial)
  }

  suspend fun approveTestimonial(id: String) = withContext(Dispatchers.IO) {
    db.testimonialDao().approveTestimonial(id)
  }

  suspend fun deleteTestimonial(id: String) = withContext(Dispatchers.IO) {
    db.testimonialDao().deleteTestimonial(id)
  }

  suspend fun deleteAdvicePost(id: String) = withContext(Dispatchers.IO) {
    db.advicePostDao().deleteAdvicePost(id)
  }

  suspend fun insertAdvicePost(post: AdvicePost) = withContext(Dispatchers.IO) {
    db.advicePostDao().insertAdvicePost(post)
  }

  suspend fun insertVolunteer(volunteer: Volunteer) = withContext(Dispatchers.IO) {
    db.volunteerDao().insertVolunteer(volunteer)
  }

  suspend fun updateAvailability(id: String, isAvailable: Boolean, status: String) = withContext(Dispatchers.IO) {
    db.volunteerDao().updateAvailability(id, isAvailable, status)
  }

  suspend fun deleteVolunteer(id: String) = withContext(Dispatchers.IO) {
    db.volunteerDao().deleteVolunteer(id)
  }

  suspend fun deleteApplication(id: String) = withContext(Dispatchers.IO) {
    db.volunteerApplicationDao().deleteApplication(id)
  }

  suspend fun getApplicationById(id: String): VolunteerApplication? = withContext(Dispatchers.IO) {
    db.volunteerApplicationDao().getApplicationById(id)
  }

  suspend fun incrementReaction(id: String) = withContext(Dispatchers.IO) {
    db.testimonialDao().incrementReaction(id)
  }

  suspend fun insertVolunteerApplication(application: VolunteerApplication) = withContext(Dispatchers.IO) {
    db.volunteerApplicationDao().insertApplication(application)
  }

  /**
   * Automatically populates the database with Zimbabwe-focused mental health elements
   * if current data does not exist in the database.
   */
  suspend fun checkAndSeedDatabase() = withContext(Dispatchers.IO) {
    try {
      val existingPosts = db.advicePostDao().getAllAdvicePosts().first()
      if (existingPosts.isEmpty()) {
        Log.d("Repository", "Seeding database with default university mental health support data...")
        
        // Seed 6 approved testimonials
        val sampleTestimonials = listOf(
          Testimonial(
            id = "t1",
            handle = "Harare_Level200",
            content = "My exams were looming and I was utterly burnt out. I felt like a failure. But sitting on the green grass near the library, a student sat next to me and just offered to share their meal. It made me realize we're all struggling together. Take a breath, you've got this.",
            category = "Mental Health",
            approved = true,
            reactionsCount = 42
          ),
          Testimonial(
            id = "t2",
            handle = "Chitown_Student",
            content = "I spent hours crying in my room thinking I might have contracted HIV because I was too scared to get tested. The fear consumed me. When I finally went to the campus discrete clinic on recommendations from a senior, they were incredibly kind. No details, no judgment. My test was negative, but the relief was the real win.",
            category = "HIV",
            approved = true,
            reactionsCount = 18
          ),
          Testimonial(
            id = "t3",
            handle = "Bulawayo_Echo",
            content = "At first, drinking on weekends was just for fun. Then it became a daily coping tool to drown the noise in my head. I thought I was alone. Today makes 30 days since my last drink, and for the first time in months, I can look at the sunrise without shame.",
            category = "Substance Use",
            approved = true,
            reactionsCount = 31
          ),
          Testimonial(
            id = "t4",
            handle = "Gweru_Aspirator",
            content = "The pressure from my parents to get perfect grades was eating me alive. I felt like I was drowning in an endless sea of assignments with zero support. Finding someone who listened without offering cheap, unsolicited advice saved my semester.",
            category = "General",
            approved = true,
            reactionsCount = 25
          ),
          Testimonial(
            id = "t5",
            handle = "Mutare_Rose",
            content = "My boyfriend was controlling where I went, who I met. I stayed because I thought nobody else would love someone like me. Breaking off that relationship was the hardest thing I've done, but breathing clean, fresh air is worth the initial pain.",
            category = "Relationships",
            approved = true,
            reactionsCount = 56
          ),
          Testimonial(
            id = "t6",
            handle = "Harare_Shadow",
            content = "Coming to Harare for the first time from my rural home was terrifying. I felt out of place, poorer than the others, and so lonely. If you're a first year reading this and feel like a shadow: you belong here. Your story has value.",
            category = "General",
            approved = true,
            reactionsCount = 49
          )
        )
        sampleTestimonials.forEach { db.testimonialDao().insertTestimonial(it) }

        // Seed 8 advice posts
        val samplePosts = listOf(
          AdvicePost(
            id = "p1",
            title = "I was failing and too ashamed to tell anyone",
            tag = "Exams",
            body = "During my second semester, I completely lost control. The coursework piled up like a mountain, and the more I fell behind, the more ashamed I became. I stopped going to lectures entirely, sleeping all day to escape the dread. If anyone asked, I lied and said everything was perfect.\n\nThe breakthrough came when a classmate noticed my absence and sent a simple text: 'Hey, missed you in lectures today. You okay?' That tiny gesture pierced through my shame. I met them near the campus gardens and admitted I was drowning. We went to the department advisor together. It wasn't magic—I had to work hard—but opening up was the first step to saving my academic life."
          ),
          AdvicePost(
            id = "p2",
            title = "I thought I was the only one drinking to cope",
            tag = "Addiction",
            body = "Every Friday started as a celebration, but by mid-semester, I was using alcohol just to feel numb enough to sleep. The stress of assignments and personal expectations was unbearable. I hid bottles in my closet, convinced that if anyone found out, I’d be expelled or shunned by my friends.\n\nOne day, I woke up feeling utterly hollow. I attended an anonymous support session on campus and heard someone else tell my exact story. Recognizing my addiction in another person's voice broke my isolation. You don't have to carry this thirst on your own. There is help, and it starts with admitting you need a hand."
          ),
          AdvicePost(
            id = "p3",
            title = "Getting tested was the scariest and best thing I did",
            tag = "HIV",
            body = "For months, I was trapped in a cycle of panic and denial. I had a persistent fear that I was HIV positive, but the stigma made me feel like my life would end if a test confirmed it. I avoided the campus wellness center out of sheer terror that someone might see me go inside.\n\nA friend eventually accompanied me to a different clinic off-campus. The nurse was professional, warm, and non-judgmental. When the results came back, I realized that modern healthcare is supportive and life-affirming. If you are hiding from a test, remember: knowing is of immense power, and you will never be alone in taking care of your wellness."
          ),
          AdvicePost(
            id = "p4",
            title = "My relationship was hurting me but I stayed — here is what helped",
            tag = "Relationships",
            body = "I was in an emotionally draining relationship, constantly being monitored and criticized. I stayed because of fear and the mistaken belief that I couldn't survive on my own. It felt like walking on eggshells every single day, draining all the energy I needed for my studies.\n\nWhat helped me break free was establishing boundaries with the support of a campus counselor who didn't judge my choices. They helped me realize that love shouldn't feel like a cage. To anyone in a toxic relationship right now: your peace of mind is precious, and there is a peaceful life waiting for you on the other side of goodbye."
          ),
          AdvicePost(
            id = "p5",
            title = "Panic attacks in the library — what I learned",
            tag = "Anxiety",
            body = "I experienced my first severe panic attack on the third floor of the main library during exams. Suddenly, my chest tightened, my vision blurred, and I felt like I couldn’t breathe. I was mortified and ran out, thinking I was losing my mind.\n\nThrough seeking help, I learned that anxiety is a physical response to overwhelming stress, not a defect in my character. I practiced mindfulness exercises like the 5-4-3-2-1 technique on the bench outside. If your heart races and you feel trapped, remember: panic is a wave that peaks and then subsides. Let it wash over you; it cannot crush you."
          ),
          AdvicePost(
            id = "p6",
            title = "I asked for help and nothing bad happened",
            tag = "General",
            body = "We are raised to be strong, to endure in silence. Asking for help is often framed as a weakness. So when my mental wellbeing spiraled, I suffered in silence, thinking that speaking out would bring shame to my family or make me look weak.\n\nBut when I finally reached out, the support I received was overwhelming. Nobody ridiculed me, and nobody called me weak. Instead, people shared their own battles. Your struggles do not define you, and asking for help is the ultimate act of bravery. You deserve to be heard and supported."
          ),
          AdvicePost(
            id = "p7",
            title = "Three months clean — what the first week was really like",
            tag = "Addiction",
            body = "The first week of quitting substance use was a physical and emotional storm. Everything in me screamed to relapse to cope with the stress of school. I felt anxious, sweaty, and completely exposed to the raw challenges of life without my usual armor.\n\nI survived by breaking days down into hours, then minutes. When the urge hit, I would walk to the campus gardens and sit on the bench, letting the sound of wind in the trees calm my heart. If you are in your first week of recovery, please hold on. The storm is violent, but it does pass, and the calm that follows is worth every agonizing minute."
          ),
          AdvicePost(
            id = "p8",
            title = "You do not have to explain your mental health to anyone",
            tag = "Mental Health",
            body = "People often expect you to have a 'valid' reason for feeling depressed or anxious. They ask, 'Why are you sad? You have good grades, a nice family.' This logic makes you feel guilty for struggling.\n\nBut mental health doesn't need a neat justification. You are allowed to struggle even if everything seems fine from the outside. You don't owe anyone a justification or explanation for how you feel. Your feelings are real, and seeking peace is your private right."
          )
        )
        samplePosts.forEach { db.advicePostDao().insertAdvicePost(it) }

        // Seed 4 Volunters
        val sampleVolunteers = listOf(
          Volunteer(
            id = "v1",
            displayName = "Tinashe Shumba",
            role = "peer",
            campus = "University of Zimbabwe (UZ)",
            isAvailable = true,
            availabilityStatus = "available",
            contactPhone = "+263 77 123 4567",
            contactWhatsapp = "https://wa.me/263771234567",
            contactEmail = "tinashe.shumba@thebench.org.zw"
          ),
          Volunteer(
            id = "v2",
            displayName = "Pastor Chipo Moyo",
            role = "pastor",
            campus = "Harare Institute of Technology (HIT)",
            isAvailable = true,
            availabilityStatus = "available",
            contactPhone = "+263 78 234 5678",
            contactWhatsapp = "https://wa.me/263782345678",
            contactEmail = "chipo.moyo@thebench.org.zw"
          ),
          Volunteer(
            id = "v3",
            displayName = "Dr. Farai Mpofu",
            role = "clinical",
            campus = "Midlands State University (MSU)",
            isAvailable = true,
            availabilityStatus = "available",
            contactPhone = "+263 71 345 6789",
            contactWhatsapp = "https://wa.me/263713456789",
            contactEmail = "farai.mpofu@thebench.org.zw"
          ),
          Volunteer(
            id = "v4",
            displayName = "Ruvimbo Gumbo",
            role = "peer",
            campus = "NUST, Bulawayo",
            isAvailable = true,
            availabilityStatus = "available",
            contactPhone = "+263 77 456 7890",
            contactWhatsapp = "https://wa.me/263774567890",
            contactEmail = "ruvimbo.gumbo@thebench.org.zw"
          )
        )
        sampleVolunteers.forEach { db.volunteerDao().insertVolunteer(it) }
      }
    } catch (e: Exception) {
      Log.e("Repository", "Seeding error", e)
    }
  }
}
