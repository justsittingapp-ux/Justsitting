package com.lawrence.justsitting

import androidx.compose.ui.graphics.Color

data class Teaching(
    val title: String,
    val subtitle: String,
    val content: String
)

data class WisdomSection(
    val title: String,
    val description: String,
    val color: Color,
    val teachings: List<Teaching>,
    val author: String
)

object WisdomRepository {
    val sections = listOf(
        // 1. SHAMATHA
        WisdomSection(
            title = "Shamatha",
            description = "Calming the mind",
            color = Color(0xFF00BCD4),
            author = "Dzongsar Jamyang Khyentse Rinpoche",
            teachings = listOf(
                Teaching(
                    title = "The Simple Technique",
                    subtitle = "THE METHOD",
                    content = "The actual technique is very simple. All the great meditators of the past advised us to sit up straight when we meditate. When we sit up straight, there is a sense of alertness, a sense of importance—it produces the right atmosphere.\n\n" +
                            "In this particular instruction, I’m going to suggest we don’t use an external object, such as a flower, but instead follow the standard Theravada tradition of using our breath as the object. So we concentrate on our breathing: we simply follow our breath in and out. That’s it. Our mind is focused on the breathing, our posture is straight, our eyes are open. That’s the essential technique: basically doing nothing."
                ),

                Teaching(
                    title = "The Art of Coming Back",
                    subtitle = "INSTRUCTIONS",
                    content = "We simply sit straight and we watch our breathing. We are not concerned with distractions, with all the thoughts that occupy our mind. We just sit—alone, by ourselves, no reference at all. Us, the breathing, and the concentration. That’s all we have.\n\n" +
                            "Then some thoughts may come, and any number of distractions: things you talked about yesterday, movies you watched last week, a conversation you just had, things you need to do tomorrow, a sudden panic—did I switch off the gas in the kitchen this morning? All of this will come, and when it does, go back to the breathing. This is the slogan of shamatha instruction: just come back."
                ),

                Teaching(
                    title = "Letting Go of Ambition",
                    subtitle = "ATTITUDE",
                    content = "If we have ambitions—even if our aim is enlightenment— then there is no meditation, because we are thinking about it, craving it, fantasizing, imagining things. That is not meditation.\n\n" +
                            "This is why an important characteristic of shamatha meditation is to let go of any goal and simply sit for the sake of sitting. We breathe in and out, and we just watch that. Nothing else. It doesn’t matter if we get enlightenment or not. It doesn’t matter if our friends get enlightened faster. Who cares? We are just breathing. We let go of our ambitions. This includes trying to do a perfect shamatha meditation. We should get rid of even that. Just sit."
                ),

                Teaching(
                    title = "Things Don't Matter",
                    subtitle = "PERSPECTIVE",
                    content = "The beautiful thing about having less obsessions and ambitions—and just sitting straight and watching the breathing—is that nothing will disturb us. Things only disturb us when we have an aim. When we have an aim, we become obsessed.\n\n" +
                            "For a few moments, things don’t matter. It doesn’t matter whether the hot water is boiling in the kettle, it doesn’t matter whether the telephone is ringing, and it doesn’t matter whether it’s one of our friends. For a few moments, things don’t matter."
                ),

                Teaching(
                    title = "Control and Naturalness",
                    subtitle = "BENEFITS",
                    content = "If you are not interested in enlightenment, you can practice shamatha to be natural—to not be so swayed by circumstances. Most of the time we are not in control of ourselves; our mind is always attracted to, or distracted by, something—our enemies, our lovers, our friends, hope, fear, jealousy, pride, attachment, aggression.\n\n" +
                            "In other words, all these phenomena control our mind. Letting go is quite important if you want to become a shamatha practitioner. We do shamatha meditation so we can achieve this power to let go."
                ),

                Teaching(
                    title = "The Snake Uncoiling",
                    subtitle = "THE PROCESS",
                    content = "Meditation is one of the rare occasions when we’re not doing anything. Otherwise, we’re always doing something, we’re always thinking something, we’re always occupied. We get lost in millions of obsessions or fixations.\n\n" +
                            "But by meditating—by not doing anything—all these fixations are revealed. Beginners might find this a little frightening, but slowly they will gain inner confidence, and these fixations will automatically lessen. The classical meditation instruction texts say our obsessions will undo themselves like a snake uncoiling itself."
                ),

                Teaching(
                    title = "Thoughts are Not Your Job",
                    subtitle = "THE MIND",
                    content = "Thoughts are coming and I’m telling you to go back to the breathing. You automatically interpret this as “We should stop the thoughts.” This is not what I mean. I’m not saying you should stop thinking.\n\n" +
                            "All I’m saying is, concentrate on the breathing. When thoughts come, don’t stop them, don’t increase them, don’t encourage them, don’t discourage them. Your job is to concentrate on the breathing. That’s it. Stopping the thoughts is not your job."
                ),

                Teaching(
                    title = "Short, Frequent, Spontaneous",
                    subtitle = "PRACTICE TIPS",
                    content = "Always do short but frequent shamatha sessions. If you’re going to meditate for fifteen minutes, start fresh at least thirty times. Over time we can start doing longer sessions. Keeping it short is important because if you do too much at the beginning, you’ll get fed up with the technique. We are human beings—we don’t like to get bored.\n\n" +
                            "Practice time is always now—it’s never in the future. Don’t ever leave your shamatha thinking, 'I’m going to do it next weekend'. Do it now. Anyway, you’re only doing it for about forty-five seconds if you’re a beginner. It’s easy."
                ),

                Teaching(
                    title = "Having Fun and Discipline",
                    subtitle = "DISCIPLINE",
                    content = "The whole purpose of Buddhism is to have fun, isn’t it? And in order to have fun you have to have control. If someone else has control over you, that’s it: there’s no fun.\n\n" +
                            "Lamas often advise us to do meditation in a group. It’s like working out—if you buy the machines and bring them home, the machines end up in the garage. But if you go to a gym, you see the other people who are diligently doing it, and it gives you inspiration. Keep it simple. Every day, do a few minutes, and, on top of that, do it spontaneously in different places—not just in front of the shrine, but everywhere."
                )
            )
        ),

        // 2. VIPASHYANA
        WisdomSection(
            title = "Vipashyana",
            description = "The penetrating insight that sees phenomena as they are.",
            color = Color(0xFF009688),
            author = "Mahayana Prajnaparamita Tradition",
            teachings = listOf(
                Teaching(
                    title = "The Eye of Prajna",
                    subtitle = "THE PURPOSE OF INSIGHT",
                    content = "Shamatha steadies and clarifies the mind; vipashyana examines what is actually taking place. Its purpose is not to produce an unusual experience, nor to replace ordinary thoughts with a philosophy of emptiness. It is to see through the mistaken assumption that the person, the mind, and the objects of experience possess an independent nature of their own.\n\n" +
                            "Prajna is not merely the ability to think correctly about reality. It is insight that has been prepared by listening, reflection, and meditation, until the meaning of the teaching becomes a living certainty. Analysis is used to expose the assumptions hidden in experience; meditation then allows the mind to become familiar with what the analysis has revealed. The measure of insight is not how profound its language sounds, but whether grasping and the suffering sustained by grasping begin to lose their authority."
                ),
                Teaching(
                    title = "Where Is the Self?",
                    subtitle = "INVESTIGATING THE PERSON",
                    content = "Begin with the person you ordinarily take to be an independent 'I'. Is this self the body, the feelings, the perceptions, the formations of mind, or consciousness? Is it identical with any one of these, or does it exist separately from them? Examine each possibility carefully. The body changes; feelings arise and pass; perceptions shift; intentions and memories are unstable; consciousness depends upon conditions and objects. None can be established as a permanent owner of experience.\n\n" +
                            "The conclusion is not that the person does not exist at all. The person exists dependently, as a designation upon the changing aggregates and their continuity. What cannot be found is a self-existing possessor standing behind them. Let this distinction become clear: the person functions conventionally, experiences the results of actions, and can cultivate the path, yet is empty of an independent essence. This is the middle of the two errors: neither an eternal self nor the annihilation of the person."
                ),
                Teaching(
                    title = "The Five Aggregates",
                    subtitle = "ANALYSING EXPERIENCE",
                    content = "What is called a person can be examined through the five aggregates: form, feeling, perception, formations, and consciousness. They are not five hidden substances inside a person. They are categories for examining the physical and mental processes through which experience is constituted. Observe them as they occur: bodily sensation, pleasant or unpleasant tone, recognition, intention and reaction, and the knowing of an object.\n\n" +
                            "Look for an owner apart from these processes. Then look for an owner within each one. The more carefully experience is examined, the less convincing the idea of a separate controller becomes. Yet the aggregates continue to function through causes and conditions. Insight does not require rejecting the body or suppressing mental activity; it releases the fixation that turns a dependently arisen process into 'me' and 'mine'. In this way, the analysis of the aggregates becomes an immediate investigation of clinging."
                ),
                Teaching(
                    title = "The Emptiness of What Appears",
                    subtitle = "PRAJNAPARAMITA",
                    content = "The investigation does not stop with the person. Every phenomenon that appears to the mind is also dependent: upon causes, parts, conditions, relations, and conceptual designation. A sound depends upon a source, a sense faculty, attention, and consciousness. A thought depends upon memories, language, habits, and present conditions. Nothing can be established as an independent thing existing from its own side.\n\n" +
                            "Emptiness does not mean that appearances vanish or that nothing functions. It means that appearances are not what ignorance takes them to be: self-grounded entities with an intrinsic nature. Because they are dependent, they can arise, change, act, and cease. Contemplate the appearance and its emptiness together. Do not turn emptiness into a hidden substance behind appearances. The very phenomenon that appears is empty; the very emptiness of the phenomenon allows it to appear dependently."
                ),
                Teaching(
                    title = "The Two Truths in Direct Experience",
                    subtitle = "APPEARANCE AND ULTIMATE ANALYSIS",
                    content = "At the conventional level, causes bring results, actions have consequences, suffering is experienced, and the path can be cultivated. At the ultimate level, when phenomena are searched for as independently established entities, none can be found. These are not two separate worlds. The same dependent phenomena that function conventionally are empty when examined ultimately.\n\n" +
                            "Do not use ultimate analysis to dismiss conventional responsibility. To understand emptiness while neglecting karma, ethics, and compassion is to misunderstand the purpose of the teaching. And do not mistake conventional appearance for proof of inherent existence. Hold both truths without confusing them: act carefully because causes and consequences function; release fixation because no person or event possesses an independent core. This union of clarity and responsibility is essential to the Mahayana path."
                ),
                Teaching(
                    title = "When Analysis Becomes Meditation",
                    subtitle = "THE UNION OF SHAMATHA AND VIPASHYANA",
                    content = "At first, insight is cultivated through deliberate examination. You ask where the self can be found, how a thought arises, or whether an object exists independently of its parts and conditions. When reasoning has exposed the impossibility of the assumed solidity, do not continue repeating the argument mechanically. Allow the mind to rest without replacing the absence of an inherent nature with another concept.\n\n" +
                            "When certainty becomes stable, alternate precise investigation with undistracted resting. If dullness or mere blankness appears, renew the inquiry. If conceptual proliferation takes over, return to the point that has been established and rest in its meaning. Shamatha without insight can remain peaceful but uninformed; analysis without stability can remain intellectual. Their union makes the mind both settled and discerning. Over time, the view is brought into the movements of daily life, where contact, feeling, thought, and reaction become occasions for recognizing dependent arising and loosening grasping."
                )
            )
        ),

        // 3. MADHYAMAKA
        WisdomSection(
            title = "Madhyamaka",
            description = "The Middle Way: freedom from every view of inherent existence.",
            color = Color(0xFFE91E63),
            author = "Nagarjuna and the Madhyamaka Tradition",
            teachings = listOf(
                Teaching(
                    title = "The Middle Way Beyond Extremes",
                    subtitle = "THE VIEW OF MADHYAMAKA",
                    content = "Madhyamaka examines the way things exist, not merely the way they appear. Ordinary perception and thought attribute an intrinsic nature to persons and phenomena: something that exists from its own side, independently of causes, parts, relations, and designation. Madhyamaka asks whether such an existence can withstand analysis. It cannot.\n\n" +
                            "The Middle Way avoids both eternalism and nihilism. Eternalism reifies phenomena as inherently established; nihilism mistakes the absence of inherent existence for the nonexistence of functioning appearances. Madhyamaka accepts neither. Things arise dependently and function conventionally, yet are empty of self-nature. This is not a compromise between two metaphysical positions. It is the relinquishing of the assumption that either existence or nonexistence can be established in the way conceptual grasping demands."
                ),
                Teaching(
                    title = "Dependent Arising Is Emptiness",
                    subtitle = "NAGARJUNA'S CENTRAL INSIGHT",
                    content = "Nāgārjuna brings dependent arising and emptiness into a single insight. Whatever arises through causes and conditions cannot possess an independent nature. If something were established entirely through itself, it would not depend upon anything; it could not be produced, altered, or affected. Dependence and inherent existence therefore contradict one another.\n\n" +
                            "A thing exists conventionally precisely through dependence: upon causes, conditions, parts, relations, and designation. Its emptiness is not a second reality concealed beneath it. Emptiness is the absence of the imagined self-existing nature of that very dependent phenomenon. This is why the teaching does not undermine the world of cause and effect. It explains how change and causal efficacy are possible. Contemplate a phenomenon and trace its dependencies; then look for the independent thing that was supposed to stand behind them. The search does not find it."
                ),
                Teaching(
                    title = "The Four Extremes",
                    subtitle = "THE LIMITS OF CONCEPTUAL GRASPING",
                    content = "When the mind tries to establish the ultimate status of phenomena, it gravitates toward four positions: that things truly exist, that they do not exist, that they both exist and do not exist, or that they neither exist nor do not exist. Madhyamaka analysis shows that none of these positions can describe the ultimate nature of dependent phenomena. Each turns the limits of conceptual thought into a claim about reality.\n\n" +
                            "Freedom from the four extremes is not a fifth position, nor a mysterious state hidden beyond the world. It is freedom from reifying any conceptual conclusion as the final nature of things. The point of analysis is not to arrive at a more subtle belief, but to loosen the mind's compulsion to establish a fixed view. Do not make 'beyond the four extremes' into an object that an observer can possess. Let the analysis release the grasping that seeks such an object."
                ),
                Teaching(
                    title = "Neither Arising Nor Cessation",
                    subtitle = "THE SEVENFOLD ANALYSIS",
                    content = "Examine how a phenomenon is said to arise. Does it arise from itself, from something entirely other, from both, or without a cause? Madhyamaka reasoning examines these possibilities and reveals the contradictions involved in treating arising as an independently established event. The analysis can be extended: a thing is not established as identical with its parts, separate from them, their possessor, their collection, or their shape.\n\n" +
                            "This does not deny that a seed grows into a plant or that actions produce results. It denies that arising, the thing that arises, or the conditions involved can be found as self-existing entities. 'Unarisen' does not mean that nothing appears; it means that no intrinsic arising can be established under ultimate analysis. Appearances continue through dependent designation and causal relations. Let reasoning do its work until the imagined foundation gives way, without turning the result into a belief that nothing happens."
                ),
                Teaching(
                    title = "The Two Truths Are Inseparable",
                    subtitle = "CONVENTIONAL AND ULTIMATE",
                    content = "Conventional truth is not a deception that can simply be discarded. It is the domain in which language works, causes produce effects, ethical choices matter, and the teachings of the Buddha lead beings toward liberation. Ultimate truth is the emptiness of these very conventional phenomena: their lack of an independent nature. The ultimate is not somewhere else, apart from the conventional.\n\n" +
                            "If conventional appearances were not empty, they would be fixed and incapable of change. If emptiness meant sheer nonexistence, there could be no path, no compassion, and no liberation. The two truths therefore illuminate one another. Seeing emptiness correctly deepens respect for dependent arising; understanding dependent arising prevents emptiness from becoming nihilism. In practice, this means neither clinging to appearances as solid nor using emptiness as an excuse to withdraw from the needs and suffering of beings."
                ),
                Teaching(
                    title = "Emptiness Itself Is Empty",
                    subtitle = "LETTING GO OF THE FINAL VIEW",
                    content = "Emptiness is taught as an antidote to the grasping at inherent existence. But if the mind begins to regard emptiness as an ultimate substance, an absolute ground, or a reality that exists independently of the phenomena it describes, the antidote has become another object of grasping. Emptiness is itself empty: it is dependently designated and has no intrinsic nature of its own.\n\n" +
                            "This is not a reason to abandon the view of emptiness. It is the completion of its meaning. The purpose of Madhyamaka is not to replace the world with an invisible absolute, but to free the mind from the compulsion to establish any phenomenon, including nirvana and emptiness, as self-existing. When analysis has loosened every position, do not construct a final position out of the absence of positions. Let conceptual elaboration subside, while conventional compassion and careful conduct remain fully alive."
                )
            )
        ),

        // 4. DZOGCHEN
        WisdomSection(
            title = "Dzogchen",
            description = "The Great Perfection: recognizing and becoming familiar with the primordial state.",
            color = Color(0xFFFF9800),
            author = "The Nyingma Dzogchen Tradition",
            teachings = listOf(
                Teaching(
                    title = "The View Must Be Introduced",
                    subtitle = "THE NECESSITY OF DIRECT TRANSMISSION",
                    content = "Dzogchen speaks of the primordial purity and spontaneous presence of awareness. Yet reading descriptions of this state, thinking about them, or producing a spacious and relaxed experience does not amount to recognizing it. The crucial point is direct introduction by a qualified teacher, followed by the student's own recognition and sustained familiarity. Without this, the language of Dzogchen can easily be mistaken for an invitation to ordinary mindfulness or for a theory that everything is already perfect.\n\n" +
                            "The instructions are called direct because they point beyond conceptual explanation to the nature of knowing itself. The teacher's introduction is not a substitute for the student's recognition, and an intellectual understanding is not the same as the certainty born of seeing. Approach the teachings with devotion, discernment, ethical discipline, and the wish to benefit beings. Do not claim recognition merely because the mind becomes quiet, open, or free of obvious thoughts."
                ),
                Teaching(
                    title = "The Ground: Primordial Purity and Spontaneous Presence",
                    subtitle = "GZHI — THE BASIS",
                    content = "Dzogchen describes the ground through two inseparable aspects. Primordial purity, ka dag, indicates that the essence is empty from the beginning, free from any fixed identity or substance. Spontaneous presence, lhun grub, indicates the unobstructed capacity for luminous appearance and knowing. These are not two separate realities and not stages that must be manufactured one after another.\n\n" +
                            "The ground is not a cosmic substance, a universal self, or an eternal witness hidden inside the person. Nor is primordial purity a blank nothingness. Emptiness and expressive clarity are inseparable. The display of experience does not compromise the empty essence; its emptiness does not prevent its vivid appearance. These words point toward what must be recognized through the lineage's instructions. They should not be turned into concepts with which the ordinary mind constructs a picture of an ultimate state."
                ),
                Teaching(
                    title = "Mind and Rigpa",
                    subtitle = "SEMS AND RIGPA",
                    content = "Dzogchen distinguishes ordinary mind, sems, from rigpa, primordial knowing. Ordinary mind operates through dualistic grasping: it follows thoughts, identifies with experiences, divides subject from object, and continually interprets what appears. Rigpa is not a refined version of this mental activity and not an observer standing apart from experience. It is the direct, non-deluded recognition of awareness's own nature, empty and lucid.\n\n" +
                            "A calm mind is not necessarily rigpa; neither is heightened attention, emotional openness, or the feeling of being a detached witness. Such experiences may be useful, but they can remain within ordinary mind if a subtle subject continues to grasp at them. The distinction cannot be settled by terminology or by adopting a Dzogchen identity. It depends upon direct introduction and recognition. The practitioner must learn to distinguish temporary experiences from genuine recognition, and to return again and again to the essential point without fabricating a special state."
                ),
                Teaching(
                    title = "The Three Essential Points",
                    subtitle = "GARAB DORJE'S INSTRUCTIONS",
                    content = "The essential instructions attributed to Garab Dorje are presented in three points: recognize your own nature; decide upon one thing and one thing only; and gain confidence in the liberation of arising thoughts. The first concerns direct introduction and recognition. The second means settling the certainty that this recognition is the heart of the path, rather than continually searching for another experience or method. The third concerns the way thoughts and appearances are liberated when their nature is recognized.\n\n" +
                            "These points are not a formula for self-confirmation. Recognition must be genuine, and confidence must be grounded in the teacher's instructions and the practitioner's direct experience. Deciding upon one thing does not mean adopting a rigid belief or refusing guidance. It means no longer mistaking temporary meditation experiences, conceptual explanations, or subtle states of stillness for the essential recognition. The three points summarize the view, meditation, and integration, but their meaning unfolds through authentic transmission and practice."
                ),
                Teaching(
                    title = "Trekcho: Cutting Through",
                    subtitle = "RESTING IN PRIMORDIAL PURITY",
                    content = "Trekcho means cutting through the tension of effortful fabrication and the grasping that sustains dualistic mind. Once rigpa has been introduced and recognized, the instruction is to remain in that recognition without constructing, correcting, or altering it. Thoughts and emotions need not be suppressed, and awareness need not be held in place by concentration. The essential point is to avoid following appearances into fixation and to avoid turning non-distraction into a rigid meditative posture.\n\n" +
                            "This is not ordinary relaxation, passive drifting, or permission to follow every impulse. If recognition is absent, simply doing nothing may leave habitual confusion untouched. If recognition is present, there is no need to manufacture a special condition or to make awareness into an object. Trekcho is the direct familiarity with the empty essence of awareness, in which whatever arises is not taken to possess an independent nature. Its depth is measured by the stability and integration of recognition, not by unusual experiences."
                ),
                Teaching(
                    title = "Self-Liberation of Thoughts",
                    subtitle = "THE NATURAL RELEASE",
                    content = "In the presence of recognition, a thought need not be followed, suppressed, or transformed by a separate meditator. It is known in its arising, and its movement releases without leaving the same chain of grasping behind. Traditional instructions compare this to a drawing on water: the appearance occurs, yet it does not remain. This is called self-liberation, because liberation is not produced by an additional act imposed upon the thought.\n\n" +
                            "Do not imitate this instruction by deliberately allowing disturbing habits to govern conduct. Nor should every moment of distraction be declared self-liberated. The point depends upon recognition: without it, thoughts continue to reinforce habitual patterns and their consequences. With increasing familiarity, the distinction between meditation and post-meditation becomes less rigid, as recognition is brought into seeing, hearing, movement, conversation, and the full range of experience. The aim is not to eliminate appearances, but to be free from the grasping that turns them into confusion."
                ),
                Teaching(
                    title = "The Continuity of Recognition",
                    subtitle = "INTEGRATION AND THE FRUIT",
                    content = "The practice does not end when formal meditation ends. The instructions emphasize becoming familiar with recognition until it is no longer confined to a quiet session or a favorable environment. Whatever appears—thought, emotion, sensation, sound, or perception—becomes the occasion to recognize rather than follow or reject. This does not make ethical distinctions irrelevant. Compassion, responsibility, and the consequences of action remain essential within the relative world.\n\n" +
                            "As recognition deepens, the habitual division between a meditator who observes and an experience being observed is progressively loosened. The natural liberation of thoughts becomes more immediate and less dependent on deliberate effort. The fruition of Dzogchen is not a trance, a permanent mood of peace, or a belief that one is already accomplished. It is the complete maturation of primordial recognition, traditionally described in terms of the exhaustion of delusion and the full manifestation of the path's wisdom and compassion."
                )
            )
        ),

        // 5. MAHAMUDRA
        WisdomSection(
            title = "Mahamudra",
            description = "The Great Seal",
            color = Color(0xFF673AB7),
            author = "Various Masters", // Autor generic pentru secțiune
            teachings = listOf(
                Teaching(
                    title = "ESSENTIAL ORAL INSTRUCTION",
                    subtitle = "HEADER",
                    content = ""
                ),
                Teaching(
                    title = "The Mind's Nature",
                    subtitle = "ESSENTIAL ORAL INSTRUCTION",
                    content = "Mahamudra is often called the 'Great Seal' because every experience is sealed with the nature of mind. \n\nMind is not a thing you can find, but it is not 'nothing'. It is like water: sometimes it is turbulent with waves (thoughts), and sometimes it is still. But whether turbulent or still, the essence is always water. In Mahamudra, we don't try to stop the waves; we simply recognize their wetness—the essence of awareness in every thought."
                ),
                Teaching(
                    title = "The Yoga of Non-Meditation",
                    subtitle = "ESSENTIAL ORAL INSTRUCTION",
                    content = "In Mahamudra, the highest form of meditation is 'non-meditation'. This doesn't mean being distracted, but rather being so natural that there is no 'meditator' trying to 'meditate'. \n\nIt is like a river that flows without effort. You don't need to push the water; it simply moves. When you stop trying to manufacture a special state of mind, the natural, unconditioned state of Mahamudra shines through. Just rest in the ordinary, present awareness."
                ),
                Teaching(
                    title = "Non-Dual View",
                    subtitle = "ESSENTIAL ORAL INSTRUCTION",
                    content = "We usually divide the world into 'subject' (me) and 'object' (the world). Mahamudra dissolves this boundary. \n\nWhen you hear a sound, there is just the 'hearing'. There isn't a 'hearer' separate from the 'sound'. By resting in this non-dual experience, we are freed from the struggle of liking or disliking, and we enter a state of profound peace where everything is seen as the play of our own mind."
                ),
                Teaching(
                    title = "THE FOUR DHARMAS OF GAMPOPA",
                    subtitle = "HEADER",
                    content = ""
                ),
                // --- GAMPOPA SELECTIONS ---
                Teaching(
                    title = "The Four Dharmas",
                    subtitle = "GAMPOPA",
                    content = "Gampopa’s Four Dharmas express the essential movement of the path. Following the wording discussed by Tony Duff in “Gampopa Teaches Essence Mahamudra”, they are presented here as:\n\n" +
                            "1. Dharma to turn to Dharma.\n" +
                            "2. Dharma to turn into the path.\n" +
                            "3. The path’s confusion to be dispelled.\n" +
                            "4. Confusion to turn into wisdom.\n\n" +
                            "The first expression is intentionally kept close to Gampopa’s wording. It is not replaced by the explanatory paraphrase “the mind turns toward Dharma.” The third is also rendered carefully: according to the Kagyu lineage explanation reported by Duff, it is the confusion belonging to the condition of being on the path that is dispelled—not simply “the path dispels confusion.” The third and fourth Dharmas therefore point to distinct aspects of the process."
                ),
                Teaching(
                    title = "Dharma to Turn to Dharma",
                    subtitle = "THE FIRST DHARMA",
                    content = "Gampopa explains the first Dharma through sustained contemplation of impermanence—of both the outer world and one’s inner life. By reflecting deeply, the practitioner comes to understand that at death all personal possessions, familiar surroundings, relatives, and every other worldly connection must be left behind. One must go alone. At that moment, anything that is not Dharma will be of no use. Death has no fixed appointment: it may come tomorrow, and there is no certainty that it will wait until next month. This contemplation is not meant to remain an idea; it must alter the direction of one’s whole life.\n\n" +
                            "Gampopa states the decisive point with unmistakable force: “If you do not give rise to the mind that there is nothing else to do except for dharma, then dharma turning to dharma will not happen.” This is not simply a recommendation to make Dharma one important interest among several. It describes a profound reordering of priorities in which the pursuit of Dharma becomes the central and governing purpose of one’s life. Without this inner resolve, Dharma may remain something one studies, admires, or practises when circumstances allow, while worldly aims continue to hold the deepest allegiance. In that case, the first Dharma has not yet occurred.\n\n" +
                            "Gampopa then turns to karma. At death, self-knowing wisdom is accompanied only by the karma one has accumulated, both virtuous and non-virtuous. One cannot inherit or appropriate karma that one has not created, and one’s own actions do not become inconsequential. The consequences of non-virtuous karma may lead to the painful states of existence; and even among gods and human beings, every form of birth remains marked by unsatisfactoriness. Wherever one is born within the six classes of beings, saṃsāra offers no secure refuge. Contemplating this is meant to deepen renunciation—not as a passing feeling of disappointment, but as a stable recognition of the urgency and necessity of liberation.\n\n" +
                            "Gampopa concludes: “For as long as renunciation has not been taken to its full measure, dharma turns to dharma does not happen.” This is the essential criterion of the first Dharma. Renunciation must become complete enough that the practitioner no longer regards worldly existence as a sufficient project or reliable refuge, and no longer postpones the Dharma as one pursuit among many. This does not require neglecting genuine responsibilities or treating other beings with indifference. Rather, it means that one’s relationship to possessions, relationships, work, time, and all worldly circumstances is transformed by the certainty that they are impermanent and cannot provide liberation. In the Mahāyāna, this renunciation is not opposed to compassion; it provides the urgency from which the wish for complete awakening for the benefit of all beings can become genuine.\n\n" +
                            "The first Dharma, then, is not fulfilled merely because one has become interested in Buddhism or adopted a spiritual practice. It occurs when contemplation of impermanence, karma, and the pervasive unsatisfactoriness of saṃsāra gives rise to an uncompromising determination: there is nothing more important than Dharma, and the time to practise is now."
                ),
                Teaching(
                    title = "Dharma to Turn into the Path",
                    subtitle = "THE SECOND DHARMA",
                    content = "The second Dharma concerns the transformation of Dharma into the actual path. Hearing, studying, reflecting on, and practising the teachings must become a sustained way of proceeding toward awakening. Dharma is no longer merely something one understands or performs; it becomes the path by which one’s view, meditation, and conduct are progressively shaped.\n\n" +
                            "In the Mahāyāna context, this path is grounded in bodhicitta and informed by the wisdom that phenomena arise dependently and are empty of inherent existence. Compassion and wisdom are not separate additions: together they give the path its full direction.\n\n" +
                            "This explanation should not be read as a claim that the phrase “Dharma to turn into the path” contains a complete technical exposition of method and wisdom. It describes the second movement in the Four Dharmas: the Dharma that has become meaningful to the practitioner is now integrated as the path itself."
                ),
                Teaching(
                    title = "The Path’s Confusion Is Dispelled",
                    subtitle = "THE THIRD DHARMA · TONY DUFF’S LINEAGE EXPLANATION",
                    content = "Tony Duff explains that the third Dharma is often translated as “the path dispels confusion,” but that this is not the interpretation supported by the Kagyu masters he consulted. Their explanation is: “the path’s confusion is dispelled.” The distinction is important, and this teaching follows that reading.\n\n" +
                            "In the tantric account described by Duff, a being who has lost connection with the ground condition of full knowledge and entered saṃsāric delusion is described as having “fallen onto the path.” Having fallen from the original condition of full knowledge, the being is now in a condition that entails a journey back toward that original condition. This journey is called being on the path.\n\n" +
                            "Accordingly, “the path’s confusion” refers to the confused condition of the being who has fallen onto this journey—the condition of having to travel back. The third Dharma points to the dispelling of that confusion. The correct practice of Buddha Dharma is what brings this about, but Duff’s point is that the wording identifies the confusion associated with being on the path, rather than simply stating that the path, as an agent, dispels confusion.\n\n" +
                            "The language of a ground condition and a fall from it must not be understood as the fall of a permanent self or an independently existing consciousness. In the Mahāmudrā context, it is a way of describing the movement from non-recognition into saṃsāric confusion and the path of return. The ground is not an eternal entity."
                ),
                Teaching(
                    title = "Confusion Turns into Wisdom",
                    subtitle = "THE FOURTH DHARMA",
                    content = "The fourth Dharma points beyond the mere removal of confusion: confusion itself turns into wisdom. This does not mean that ordinary confusion, as confusion, is already realization, or that every thought and emotion is automatically wisdom. It means that when the nature of experience is genuinely recognized, what was experienced in confusion is liberated through that recognition and is known as wisdom.\n\n" +
                            "In Mahāmudrā, thoughts and emotions do not have to be forcibly stopped for the nature of mind to be recognized. Yet simply allowing thoughts to arise, or remaining in a calm and non-conceptual state, is not by itself the realization indicated here. The decisive point is recognition of their nature: appearances are vivid, while no independent or solid essence can be found.\n\n" +
                            "The third and fourth Dharmas should therefore not be collapsed into one. The third concerns the dispelling of the confused condition associated with being on the path, according to the lineage explanation given by Duff. The fourth expresses the culmination in which confusion is transformed through recognition and dawns as wisdom."
                ),
                Teaching(
                    title = "GAMPOPA ENTITY MAHAMUDRA",
                    subtitle = "HEADER",
                    content = ""
                ),
                Teaching(
                    title = "This Path has eight sections",
                    subtitle = "DIALOGUE",
                    content = "The Mahamudra path is structured in eight dimensions which, when integrated into daily practice, anchor you firmly in the state of awakening:\n\n" +
                            "1. Omniscience (Knowledge of all aspects): It arises when you stop separating the mind from its thoughts, recognizing both as the four bodies of Buddha.\n" +
                            "2. Knowledge of the Path: It is born from the certainty that absolutely every experience is, in itself, the path to liberation.\n" +
                            "3. Knowledge of the Ground: This is not a skill acquired through effort, but the recognition that a thought is, by its very nature, primordially pure.\n" +
                            "4. Full Manifestation: It appears when you understand that the source (cause), the practice (path), and the result (fruit) are a single indivisible “entity.”\n" +
                            "5. Realization of the Summit (the Peak): As wisdom sharpens, it refines itself naturally, without effort, reaching the pinnacle of clarity.\n" +
                            "6. Gradual Realization: This is the process of integrating everything step by step, without trying to eliminate or suppress any thought.\n" +
                            "7. Instantaneous Enlightenment: It is the lightning-like recognition, in any moment of presence, that all phenomena share the same value and essence (equality).\n" +
                            "8. Realization (Dharmakāya): Everything that exists is experienced as the infinite play of the enlightened mind, leading to ultimate perfection.\n\n" +
                            "Here Gampopa uses the structure of the famous text Abhisamayālaṅkāra (The Ornament of Realizations), but he “translates” it into the direct language of Mahamudra. The key point is non-duality.\n\n" +
                            "Thought as Ground and Path: Gampopa insists that one does not need to become “skilled” in the sense of manipulating the mind. The secret lies in recognizing the primordial nature of thought. If you see that a thought is already Dharmakāya, then there is nothing you need to “do” with it. This is the Knowledge of the Ground.\n\n" +
                            "Without abandoning thoughts: In many paths, thoughts are abandoned in order to reach tranquility. In Mahamudra, Gradual Realization means learning to “ride” the waves of thoughts without being knocked down by them.\n\n" +
                            "The equality of phenomena (Nyam-nyi): This is a radical experience. From the perspective of wisdom (prajñā), a thought of anger and a thought of love have the same “substance” (luminous emptiness). They are equal. When this is realized, instant enlightenment occurs because one no longer wastes time judging or choosing between them.\n\n" +
                            "Irreversibility: This is the stage at which the practitioner can no longer be deceived by appearances. Once you have seen the “mechanism” through which reality is projected by the mind, you can no longer believe in its solidity—just as you cannot be frightened by a paper tiger once you know what it is made of.\n\n" +
                            "The essence: Mahamudra transforms the entire complex architecture of Buddhist philosophy into a direct experience, where everything is recognized as the activity of Dharmakāya.\n"
                ),
                Teaching(
                    title = "Entity Mahamudra (śūnyatā)",
                    subtitle = "INSTRUCTION",
                    content = "I asked the Master: ‘How should we understand emptiness? Is it a state of extreme purity perceived by someone? Is it a concept upon which the mind reflects, telling itself “everything is empty”? Or is it that emptiness which transcends any description or mental construction?’\n\n" +
                            "He answered me: ‘The first two are merely projections of the mind. True emptiness is that which lies beyond any conceptual elaboration.\n\n" +
                            "Rigpa (aware presence) and emptiness (the absence of any solid nature) arise together, simultaneously. This union, this co-emergence, has always existed within us, from the primordial state. The moment you recognize this state is itself the moment of awakening\n\n" +
                            "Here Gampopa distinguishes between experienced emptiness and conceptualized emptiness.\n\n" +
                            "The trap of the experiencer: Many meditators reach a state of deep and “pure” calm and believe that this is emptiness. Gampopa says “no,” because there is still an “I” (an experiencer) enjoying that purity. It is still a form of duality.\n\n" +
                            "The trap of the thinker: This is philosophical emptiness. If you sit in meditation repeating to yourself, “everything is empty of substance,” you remain in the domain of the intellect. The thought “this is emptiness” is not emptiness—it is just another thought.\n\n" +
                            "Freedom from elaborations (Niṣprapañca / Trödral): This is the Entity itself. It refers to a state that cannot be described by “it is,” “it is not,” “both,” or “neither.” It is raw reality before the mind manages to place any label upon it.\n\n" +
                            "Co-emergence (Sahaja): This is the central concept in Mahamudra.\n\n" +
                            "Rigpa (clarity/luminosity) and emptiness (space/the absence of form) are not two things that come together; they are like fire and its heat.\n\n" +
                            "The mind is empty (it has no form, color, or location), yet at the same time it is aware (it perceives and knows).\n\n" +
                            "You cannot have one without the other. This unity is called the co-emergence of wisdom.\n\n" +
                            "The essence: Wisdom is not something you construct; it is the recognition that your mind has always been this perfect unity of space and luminosity, beyond all words.\n"
                )
            )
        ),

        // 6. GLOSSARY (EXTENDED)
        WisdomSection(
            title = "Glossary",
            description = "Comprehensive reference of the Path's terminology.",
            color = Color(0xFFB0BEC5), // Steel Grey
            author = "Traditional Definitions",
            teachings = listOf(
                Teaching(
                    title = "Shamatha",
                    subtitle = "CALM ABIDING",
                    content = "A meditation practice aimed at developing a stable, focused, and peaceful state of mind by resting attention on an object, such as the breath. It is the essential foundation for all higher insights."
                ),
                Teaching(
                    title = "Vipashyana",
                    subtitle = "INSIGHT",
                    content = "Often translated as 'insight' or 'clear seeing'. It is the practice of investigating the nature of reality and the mind, leading to an understanding of impermanence and emptiness."
                ),
                Teaching(
                    title = "Shunyata",
                    subtitle = "EMPTINESS",
                    content = "The realization that all phenomena are empty of a permanent, independent existence. It does not mean nothingness, but rather that things arise through interdependence."
                ),
                Teaching(
                    title = "Madhyamaka",
                    subtitle = "THE MIDDLE WAY",
                    content = "A tradition of Buddhist philosophy that avoids the extremes of Eternalism and Nihilism. It focuses on the 'Two Truths' and the deconstruction of solid reality through logic."
                ),
                Teaching(
                    title = "Dzogchen",
                    subtitle = "GREAT PERFECTION",
                    content = "The realization that the mind is already perfect and pure as it is. It emphasizes resting in the natural state without effort or 'doing'."
                ),
                Teaching(
                    title = "Mahamudra",
                    subtitle = "THE GREAT SEAL",
                    content = "A tradition where every experience is 'sealed' with the nature of mind. It emphasizes the recognition of the essence of awareness in every thought and emotion."
                ),
                Teaching(
                    title = "Rigpa",
                    subtitle = "PURE AWARENESS",
                    content = "A Tibetan term for 'innermost awareness' or 'pure intelligence'. It refers to the ground state of the mind, which is naturally empty, lucid, and unobstructed."
                ),
                Teaching(
                    title = "The Five Skandhas",
                    subtitle = "AGGREGATES",
                    content = "The five components (form, feeling, perception, mental formations, and consciousness) that make up a person's experience. Analysis shows no solid 'Self' exists within them."
                ),
                Teaching(
                    title = "Pratityasamutpada",
                    subtitle = "DEPENDENT ARISING",
                    content = "The principle that all things arise in dependence upon causes and conditions. Nothing exists in isolation; everything is part of an infinite web of interconnection."
                ),
                Teaching(
                    title = "Anicca / Anatta / Dukkha",
                    subtitle = "THE THREE MARKS",
                    content = "The three characteristics of existence: Impermanence (Anicca), Non-Self (Anatta), and Suffering/Unsatisfactoriness (Dukkha)."
                ),
                Teaching(
                    title = "Dharmakaya",
                    subtitle = "TRUTH BODY",
                    content = "The unconditioned, formless essence of the awakened mind. It is the ultimate state where everything is experienced as the play of enlightened mind."
                ),
                Teaching(
                    title = "Bodhicitta",
                    subtitle = "AWAKENED HEART",
                    content = "The altruistic and compassionate attitude that values others more than oneself. It is considered a technical tool for 'thinning out' the fixation on an ego."
                ),
                Teaching(
                    title = "Non-Dualism (Advaya)",
                    subtitle = "BEYOND DUALITY",
                    content = "The realization that the boundary between 'subject' (me) and 'object' (the world) is a mental illusion. It refers to the unified nature of experience."
                ),
                Teaching(
                    title = "Relative & Ultimate Truth",
                    subtitle = "THE TWO TRUTHS",
                    content = "Relative truth is how things appear to function in daily life; Ultimate truth is their empty, interdependent nature. Wisdom is the union of both."
                ),
                Teaching(
                    title = "Sahaja",
                    subtitle = "CO-EMERGENCE",
                    content = "The central concept in Mahamudra where clarity (Rigpa) and emptiness arise together simultaneously. They are inseparable, like fire and its heat."
                ),
                Teaching(
                    title = "Samsara",
                    subtitle = "CYCLIC EXISTENCE",
                    content = "The beginningless cycle of birth, suffering, and death driven by ignorance and attachment. It is the world of deceptive appearances."
                ),
                Teaching(
                    title = "Dharma",
                    subtitle = "THE TEACHINGS",
                    content = "The laws of reality and the path leading to liberation from suffering. It becomes authentic only through reflection on impermanence and renunciation."
                ),
                Teaching(
                    title = "Rang Rig",
                    subtitle = "SELF-PRESENT CLARITY",
                    content = "Self-knowing wisdom that is not a person or an observer, but a clarity unsupported by any basis."
                ),
                Teaching(
                    title = "The Eight Worldly Concerns",
                    subtitle = "MUNDANE ATTACHMENTS",
                    content = "The desires for gain, fame, praise, or pleasure, and the fear of their opposites. These keep the mind tied to Samsara and prevent authentic Dharma practice."
                )
            )
        )
    )
}