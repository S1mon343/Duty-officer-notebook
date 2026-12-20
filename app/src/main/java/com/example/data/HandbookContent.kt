package com.example.data

import com.example.model.CalloutTone
import com.example.model.ChannelInfo
import com.example.model.Chapter
import com.example.model.ChapterId
import com.example.model.ContentBlock
import com.example.model.DetailCardData
import com.example.model.MessageTemplate
import com.example.model.RichParagraph
import com.example.model.SearchEntry
import com.example.model.StatAccent
import com.example.model.StatCardData
import com.example.model.TemplateField
import com.example.model.TextSpan
import com.example.model.WorkflowStep

object HandbookContent {

    val keyChannels: List<ChannelInfo> = listOf(
        ChannelInfo(
            name = "Officers Chat",
            description = "Shift swap requests and confirmed handovers, burn-off and prescribed burn notifications.",
        ),
        ChannelInfo(
            name = "Deployment Channel",
            description = "Incoming strike team activations, crew callouts, and muster logistics.",
        ),
        ChannelInfo(
            name = "Mawson BA Changeover Channel",
            description = "Breathing Apparatus cylinder refilling and compressor servicing requests.",
        ),
    )

    val templates: List<MessageTemplate> = listOf(
        MessageTemplate(
            id = "tmpl-swap",
            headerTitle = "OFFICERS CHAT TEMPLATE: SHIFT SWAP",
            shortTitle = "Duty Officer Shift Swap",
            channelName = "Officers Chat",
            chapterId = ChapterId.CH1,
            rawText = """
                🚨 DUTY OFFICER SWAP REQUEST
                • Rostered Officer: [Your Name]
                • Unavailability Window: [Start Date/Time] to [End Date/Time]
                • Reason: [Brief note]
                • Request: Can an Officer please cover this period?
                *Please confirm here so the Duty Phone can be diverted.*
            """.trimIndent(),
            fields = listOf(
                TemplateField("officer", "Rostered Officer", "[Your Name]"),
                TemplateField("start", "Start Date / Time", "[Start Date/Time]"),
                TemplateField("end", "End Date / Time", "[End Date/Time]"),
                TemplateField("reason", "Reason", "[Brief note]"),
            ),
        ),
        MessageTemplate(
            id = "tmpl-deploy",
            headerTitle = "DEPLOYMENT CHANNEL TEMPLATE",
            shortTitle = "Strike Team Deployment",
            channelName = "Deployment Channel",
            chapterId = ChapterId.CH3,
            rawText = """
                🚒 STRIKE TEAM DEPLOYMENT ACTIVATION
                • Tasking / Location: [Location / Inc #]
                • Appliance: [Appliance Type/Callsign]
                • Muster Time: [Time at Station]
                • Departure / Staging: [Time & Destination]
                • Expected Duration: [e.g. 12-hour shift]
                Please reply below with availability. Duty Officer will confirm crew list and notify Group DO.
            """.trimIndent(),
            fields = listOf(
                TemplateField("location", "Tasking / Location", "[Location / Inc #]"),
                TemplateField("appliance", "Appliance / Callsign", "[Appliance Type/Callsign]"),
                TemplateField("muster", "Muster Time", "[Time at Station]"),
                TemplateField("departure", "Departure & Staging", "[Time & Destination]"),
                TemplateField("duration", "Expected Duration", "[e.g. 12-hour shift]"),
            ),
        ),
        MessageTemplate(
            id = "tmpl-ba",
            headerTitle = "MAWSON BA CHANGEOVER CHANNEL TEMPLATE",
            shortTitle = "BA Cylinder Refill Request",
            channelName = "Mawson BA Changeover Channel",
            chapterId = ChapterId.CH5,
            rawText = """
                🧯 BA CYLINDER REFILL REQUEST
                • Person in Charge / OIC: [Name]
                • Event / Activity: [Incident # / Training Drill]
                • Cylinders Requiring Refill: [Quantity & Type]
                • Spares Swapped: [Yes / No]
                • Location of Empty Bottles: [Station Cache / Rack]
            """.trimIndent(),
            fields = listOf(
                TemplateField("oic", "Person in Charge / OIC", "[Name]"),
                TemplateField("event", "Event / Activity", "[Incident # / Training Drill]"),
                TemplateField("cylinders", "Cylinders Requiring Refill", "[Quantity & Type]"),
                TemplateField("spares", "Spares Swapped (Yes / No)", "[Yes / No]"),
                TemplateField("location", "Location of Empty Bottles", "[Station Cache / Rack]"),
            ),
        ),
        MessageTemplate(
            id = "tmpl-burn",
            headerTitle = "OFFICERS CHAT TEMPLATE: BURN-OFF NOTIFICATION",
            shortTitle = "Prescribed Burn / Burn-Off",
            channelName = "Officers Chat",
            chapterId = ChapterId.CH6,
            rawText = """
                🔥 NOTIFIED PRESCRIBED BURN / BURN-OFF
                • Property / Location: [Address & Map Grid]
                • Contact Person: [Name & Phone]
                • Fuel / Burn Type: [e.g. Stubble / Heap / Paddock]
                • Time Window: [Start Time] to [Expected Completion]
                *Posted for leadership situational awareness in case of 000 call.*
            """.trimIndent(),
            fields = listOf(
                TemplateField("property", "Property / Location", "[Address & Map Grid]"),
                TemplateField("contact", "Contact Person & Phone", "[Name & Phone]"),
                TemplateField("fuel", "Fuel / Burn Type", "[e.g. Stubble / Heap / Paddock]"),
                TemplateField("start", "Start Time", "[Start Time]"),
                TemplateField("completion", "Expected Completion", "[Expected Completion]"),
            ),
        ),
    )

    fun templateById(id: String): MessageTemplate? = templates.firstOrNull { it.id == id }

    val chapters: List<Chapter> = listOf(
        // COVER & OVERVIEW
        Chapter(
            id = ChapterId.COVER,
            eyebrow = "Brigade Leadership Directive",
            title = "Duty Officer Handbook",
            leadText = "Standard operating procedures, governance guidelines, dispatch protocols, and operational workflows for incoming Duty Officers.",
            blocks = listOf(
                ContentBlock.StatGrid(
                    cards = listOf(
                        StatCardData(
                            label = "Roster Frequency",
                            value = "1 in 7",
                            description = "Strict 7-week officer cycle. Constant shift ownership.",
                        ),
                        StatCardData(
                            label = "Page Acknowledgment",
                            value = "≤ 6 min",
                            description = "With Adelaide Fire quoting the active incident number.",
                            accent = StatAccent.LEFT_CRIMSON,
                            highlightValueCrimson = true,
                        ),
                        StatCardData(
                            label = "FDS Appliance Notice",
                            value = "48 hrs",
                            description = "Mandatory notice to MDO for appliance movement inside season.",
                        ),
                    ),
                ),
                ContentBlock.Callout(
                    tone = CalloutTone.INFO,
                    title = "Purpose of this Document",
                    paragraphs = listOf(
                        RichParagraph(
                            "This digital handbook serves as the single source of truth for the Duty Officer of the week. It outlines pre-dispatch responsibilities, Total Fire Ban day routines, airbase manning limits, equipment cylinder replenishment, and administrative handoffs.",
                        ),
                    ),
                ),
                ContentBlock.ChannelDirectory(
                    title = "Summary of Key Channels",
                    channels = keyChannels,
                ),
            ),
        ),

        // SECTION 1: Availability, Swaps & Shift Commitment
        Chapter(
            id = ChapterId.CH1,
            eyebrow = "Section 1 • Standard Operating Procedure",
            title = "Duty Officer Availability, Swaps & Shift Commitment",
            blocks = listOf(
                ContentBlock.SectionHeading("Commitment & Shift Ownership"),
                ContentBlock.BodyText(
                    RichParagraph(
                        listOf(
                            TextSpan("Ensure the rostered Duty Officer remains on duty for the day. Shifts operate on a strict rotation ("),
                            TextSpan("once every 7 weeks", bold = true),
                            TextSpan(")."),
                        ),
                    ),
                ),
                ContentBlock.Callout(
                    tone = CalloutTone.WARNING,
                    title = "Total Fire Ban (TFB) Shift Ownership Rule",
                    paragraphs = listOf(
                        RichParagraph(
                            listOf(
                                TextSpan("Condition A (Sufficient Crew Available): ", bold = true),
                                TextSpan("If you are rostered on duty for any particular TFB and there are sufficient Officers available to crew the appliances, "),
                                TextSpan("you must fulfill your shift", italic = true),
                                TextSpan(" as there is no need for a swap out."),
                            ),
                        ),
                        RichParagraph(
                            listOf(
                                TextSpan("Condition B (Crew Shortage): ", bold = true),
                                TextSpan("IF however you are one that can be available to man the trucks, "),
                                TextSpan("swap out the night before", italic = true),
                                TextSpan(" with an officer who cannot attend."),
                            ),
                        ),
                    ),
                ),
                ContentBlock.SectionHeading("Shift Handover / Swapping Shifts"),
                ContentBlock.WorkflowChecklist(
                    checklistId = "swap_workflow",
                    intro = "If circumstances arise where you cannot cover your shift and a swap is required, follow this protocol:",
                    steps = listOf(
                        WorkflowStep(
                            id = "ch1_step_1",
                            number = 1,
                            title = "Post in Officers Chat",
                            description = RichParagraph(
                                "Post a message in the Officers Chat stating the exact duration of your unavailability and request coverage.",
                            ),
                        ),
                        WorkflowStep(
                            id = "ch1_step_2",
                            number = 2,
                            title = "Receive Coverage Confirmation",
                            description = RichParagraph(
                                "Wait until another officer explicitly confirms they will cover the shift timeframe.",
                            ),
                        ),
                        WorkflowStep(
                            id = "ch1_step_3",
                            number = 3,
                            title = "Divert the Duty Phone",
                            description = RichParagraph(
                                "Once confirmed, immediately ensure the brigade Duty Phone is diverted to that individual.",
                            ),
                            isCritical = true,
                        ),
                    ),
                ),
                ContentBlock.EmbeddedTemplate("tmpl-swap"),
            ),
        ),

        // SECTION 2: General Incident Response
        Chapter(
            id = ChapterId.CH2,
            eyebrow = "Section 2 • Standard Operating Procedure",
            title = "General Incident Response",
            blocks = listOf(
                ContentBlock.Callout(
                    tone = CalloutTone.ALERT,
                    title = "Incident Acknowledgement Benchmark",
                    paragraphs = listOf(
                        RichParagraph(
                            listOf(
                                TextSpan(
                                    "Acknowledge the page with Adelaide Fire stating the incident number strictly within 6 minutes.",
                                    bold = true,
                                ),
                            ),
                        ),
                    ),
                    showAckTimer = true,
                ),
                ContentBlock.DetailCardGrid(
                    cards = listOf(
                        DetailCardData(
                            eyebrow = "Dispatch Step 1",
                            title = "Crew Availability & Dispatch Monitoring",
                            body = RichParagraph(
                                listOf(
                                    TextSpan("Immediately check member availability on BART. If availability is falling short, "),
                                    TextSpan("default sooner rather than later", bold = true),
                                    TextSpan(" to avoid turnout delays."),
                                ),
                            ),
                            criticalNote = "If BART is not updated: Trigger \"Extra Crew\" from the alpha box.",
                        ),
                        DetailCardData(
                            eyebrow = "Dispatch Step 2",
                            title = "Crew Support & Welfare",
                            body = RichParagraph(
                                "Check the experience profile of attending members. If an inexperienced crew responds at the station, contact them by phone to discuss any concerns, ensure they feel comfortable attending, and provide guidance as needed.",
                            ),
                        ),
                    ),
                ),
            ),
        ),

        // SECTION 3: TFB & Strike Team Operations
        Chapter(
            id = ChapterId.CH3,
            eyebrow = "Section 3 • Standard Operating Procedure",
            title = "Total Fire Ban (TFB) & Strike Team Operations",
            blocks = listOf(
                ContentBlock.Callout(
                    tone = CalloutTone.WARNING,
                    title = "Total Fire Ban (TFB) Procedures",
                    bullets = listOf(
                        RichParagraph(
                            listOf(
                                TextSpan("Operate an automated polling/availability system requesting member availability for the next 24-hour period ("),
                                TextSpan("Day, Night or Both", bold = true),
                                TextSpan(")."),
                            ),
                        ),
                        RichParagraph(
                            "The regional BART broadcast message will reflect brigade availability to Group and Region.",
                        ),
                    ),
                ),
                ContentBlock.SectionHeading("Strike Teams & Deployment Requests"),
                ContentBlock.WorkflowChecklist(
                    checklistId = "strike_team_workflow",
                    intro = "When an activation page is received via email or BART:",
                    steps = listOf(
                        WorkflowStep(
                            id = "ch3_step_1",
                            number = 1,
                            title = "Initial Notification",
                            description = RichParagraph(
                                "Pagers will direct Captains to read incoming email dispatch details.",
                            ),
                        ),
                        WorkflowStep(
                            id = "ch3_step_2",
                            number = 2,
                            title = "Review & Channel Notice",
                            description = RichParagraph(
                                listOf(
                                    TextSpan("Read the email and post all operational details directly into the "),
                                    TextSpan("Deployment Channel", bold = true),
                                    TextSpan("."),
                                ),
                            ),
                        ),
                        WorkflowStep(
                            id = "ch3_step_3",
                            number = 3,
                            title = "Alert Crew",
                            description = RichParagraph(
                                "Send an alert/pager message instructing personnel to monitor the Deployment Channel.",
                            ),
                        ),
                        WorkflowStep(
                            id = "ch3_step_4",
                            number = 4,
                            title = "Crew Selection",
                            description = RichParagraph(
                                "Review personnel responses, build an appropriately skilled and balanced crew, and advise the Group Duty Officer (Group DO).",
                            ),
                        ),
                        WorkflowStep(
                            id = "ch3_step_5",
                            number = 5,
                            title = "Coordination",
                            description = RichParagraph(
                                "Set up a dedicated crew chat and liaise directly with deployment personnel regarding muster times, logistics, and arrangements.",
                            ),
                        ),
                        WorkflowStep(
                            id = "ch3_step_6",
                            number = 6,
                            title = "Crew Return & Replenishment",
                            description = RichParagraph(
                                "Liaise with crew leader and monitor appliance return through Google Maps. Organise a changeover crew for replenishment of the appliance.",
                            ),
                            isCritical = true,
                        ),
                    ),
                ),
                ContentBlock.EmbeddedTemplate("tmpl-deploy"),
            ),
        ),

        // SECTION 4: Air Base Operations & Appliance Movements
        Chapter(
            id = ChapterId.CH4,
            eyebrow = "Section 4 • Standard Operating Procedure",
            title = "Air Base Operations & Appliance Movements",
            blocks = listOf(
                ContentBlock.Callout(
                    tone = CalloutTone.INFO,
                    title = "Air Base Attendance Limits",
                    paragraphs = listOf(
                        RichParagraph("When Air Base support is requested:"),
                    ),
                    bullets = listOf(
                        RichParagraph(
                            listOf(
                                TextSpan("Dispatch a "),
                                TextSpan("minimum of 1 personnel (with Work Around Aircraft certification)", bold = true),
                                TextSpan(" up to a "),
                                TextSpan("strict maximum of 3 personnel", bold = true),
                                TextSpan("."),
                            ),
                        ),
                        RichParagraph("McLaren Flat members to be additional airbase members."),
                    ),
                ),
                ContentBlock.SectionHeading("Truck Movements & MDO Notice"),
                ContentBlock.BodyText(
                    RichParagraph(
                        "Advance notification to the MDO is required prior to taking an appliance away from operational station readiness:",
                    ),
                ),
                ContentBlock.StatGrid(
                    cards = listOf(
                        StatCardData(
                            label = "Fire Danger Season",
                            value = "48 Hours",
                            description = "Inside the Fire Danger Season (FDS): Provide 48 hours' notice to the MDO.",
                            accent = StatAccent.TOP_CRIMSON,
                            highlightValueCrimson = true,
                        ),
                        StatCardData(
                            label = "Non-Fire Danger Season",
                            value = "24 Hours",
                            description = "Outside the Fire Danger Season (FDS): Provide 24 hours' notice to the MDO.",
                            accent = StatAccent.TOP_BLUE,
                        ),
                    ),
                ),
                ContentBlock.Callout(
                    tone = CalloutTone.SUCCESS,
                    title = "Winter Training Course Exemption",
                    paragraphs = listOf(
                        RichParagraph(
                            listOf(
                                TextSpan("AirOps vehicle for training courses during winter only: "),
                                TextSpan("No requirement to take appliance offline.", bold = true),
                            ),
                        ),
                    ),
                ),
            ),
        ),

        // SECTION 5: Equipment & Logistics
        Chapter(
            id = ChapterId.CH5,
            eyebrow = "Section 5 • Standard Operating Procedure",
            title = "Equipment & Logistics",
            blocks = listOf(
                ContentBlock.Callout(
                    tone = CalloutTone.WARNING,
                    title = "Breathing Apparatus (BA) Cylinder Changeover",
                    paragraphs = listOf(
                        RichParagraph(
                            listOf(
                                TextSpan("The person in charge of any event, incident, or training drill requiring cylinder refills must submit a request in the "),
                                TextSpan("Mawson BA Changeover Channel", bold = true),
                                TextSpan("."),
                            ),
                        ),
                    ),
                ),
                ContentBlock.EmbeddedTemplate("tmpl-ba"),
            ),
        ),

        // SECTION 6: Administrative, Membership & Operational Enquiries
        Chapter(
            id = ChapterId.CH6,
            eyebrow = "Section 6 • Standard Operating Procedure",
            title = "Administrative, Membership & Operational Enquiries",
            blocks = listOf(
                ContentBlock.DetailCardGrid(
                    cards = listOf(
                        DetailCardData(
                            eyebrow = "Situational Awareness",
                            title = "Prescribed Burn & Burn-Off Notifications",
                            body = RichParagraph(
                                listOf(
                                    TextSpan("Post all burn-off notification details directly into the "),
                                    TextSpan("Officers Chat", bold = true),
                                    TextSpan(". This ensures full situational awareness across the leadership team in case an alert call is received while the Duty Officer is unavailable to take it."),
                                ),
                            ),
                        ),
                        DetailCardData(
                            eyebrow = "Recruitment",
                            title = "New Membership Inquiries",
                            body = RichParagraph(
                                listOf(
                                    TextSpan("Forward all incoming recruitment and membership inquiries directly to "),
                                    TextSpan("Grasshopper", bold = true),
                                    TextSpan("."),
                                ),
                            ),
                        ),
                        DetailCardData(
                            eyebrow = "Reporting & Governance",
                            title = "SACAD & Operational Issues",
                            body = RichParagraph(
                                listOf(
                                    TextSpan("Any SACAD discrepancies, operational forms, or reporting queries directed to the Group must be completed and submitted by the "),
                                    TextSpan("Duty Officer of the week", bold = true),
                                    TextSpan("."),
                                ),
                            ),
                        ),
                    ),
                ),
                ContentBlock.EmbeddedTemplate("tmpl-burn"),
            ),
        ),
    )

    val searchIndex: List<SearchEntry> = listOf(
        SearchEntry(
            chapterId = ChapterId.CH1,
            title = "Shift Rotation & Ownership",
            description = "7 weeks cycle strict rotation Duty Officer remains on duty.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH1,
            title = "TFB Swap Rules",
            description = "Sufficient officers fulfill shift. Available to man trucks swap out night before.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH1,
            title = "Shift Handover & Phone Divert",
            description = "Officers Chat request duration confirm divert duty phone.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH2,
            title = "6-Minute Page Acknowledgment",
            description = "Acknowledge page with Adelaide Fire incident number strictly within 6 minutes.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH2,
            title = "BART Crew Availability & Alpha Box",
            description = "Check BART immediately default sooner trigger Extra Crew from alpha box.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH2,
            title = "Crew Welfare & Guidance",
            description = "Check experience profile phone station inexperienced crew discuss guidance.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH3,
            title = "Total Fire Ban 24-Hour Polling",
            description = "Automated availability polling Day Night Both regional BART broadcast.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH3,
            title = "Strike Team Activation Workflow",
            description = "Captains email Deployment Channel alert crew advise Group DO dedicated chat.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH3,
            title = "Google Maps Return & Replenishment",
            description = "Monitor appliance return through Google maps organise changeover crew.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH4,
            title = "Air Base Attendance Limits",
            description = "Min 1 Work Around Aircraft max 3 personnel McLaren Flat additional.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH4,
            title = "Truck Movements Notice to MDO",
            description = "Inside FDS 48 hours notice. Outside FDS 24 hours notice to MDO.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH4,
            title = "Winter AirOps Vehicle Exemption",
            description = "Winter training courses no requirement to take appliance offline.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH5,
            title = "Mawson BA Cylinder Changeover",
            description = "Refill request submitted in Mawson BA Changeover Channel.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH6,
            title = "Prescribed Burns in Officers Chat",
            description = "Post burn-off details in Officers Chat for situational awareness.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH6,
            title = "New Membership & Grasshopper",
            description = "Forward recruitment and membership inquiries directly to Grasshopper.",
        ),
        SearchEntry(
            chapterId = ChapterId.CH6,
            title = "SACAD Discrepancies & Reporting",
            description = "SACAD issues and reporting completed by Duty Officer of the week.",
        ),
    )

    val quickBenchmarks: List<StatCardData> = listOf(
        StatCardData(
            label = "Page Acknowledgment",
            value = "≤ 6 min",
            description = "Adelaide Fire with active incident number.",
            accent = StatAccent.LEFT_CRIMSON,
            highlightValueCrimson = true,
        ),
        StatCardData(
            label = "Roster Cycle",
            value = "1 in 7",
            description = "Strict 7-week Duty Officer rotation.",
        ),
        StatCardData(
            label = "Inside FDS Notice",
            value = "48 hrs",
            description = "Advance MDO notice for appliance movement.",
            accent = StatAccent.TOP_CRIMSON,
            highlightValueCrimson = true,
        ),
        StatCardData(
            label = "Outside FDS Notice",
            value = "24 hrs",
            description = "Advance MDO notice outside fire danger season.",
            accent = StatAccent.TOP_BLUE,
        ),
        StatCardData(
            label = "Air Base Crew",
            value = "1 – 3",
            description = "Min 1 Work Around Aircraft; max 3 (+ McLaren Flat).",
        ),
    )

    fun buildPlainTextSummary(): String = buildString {
        appendLine("DUTY OFFICER HANDBOOK — STANDARD OPERATING PROCEDURES")
        appendLine("====================================================")
        appendLine("• Roster Frequency: 1 in 7 weeks")
        appendLine("• Page Acknowledgment: ≤ 6 minutes with Adelaide Fire quoting incident number")
        appendLine("• Appliance Movement Notice to MDO: 48 hrs inside FDS / 24 hrs outside FDS")
        appendLine("• Air Base Limits: Min 1 (Work Around Aircraft) to max 3 (+ McLaren Flat)")
        appendLine("• BA Refills: Submit in Mawson BA Changeover Channel")
        appendLine("• Burn-Offs: Post in Officers Chat | Recruitment: Forward to Grasshopper")
        appendLine("• SACAD & Group Reporting: Completed by Duty Officer of the week")
    }
}
