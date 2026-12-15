package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LockPerson
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UserPreferencesState
import com.example.model.RoadmapTask
import com.example.ui.components.PrivacySecurityPolicySheet
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.EmeraldAccent
import com.example.viewmodel.ProfileSyncUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    prefs: UserPreferencesState,
    roadmapTasks: List<RoadmapTask>,
    syncState: ProfileSyncUiState,
    isSavingProfile: Boolean,
    onSaveProfile: (
        displayName: String,
        age: Int?,
        course: String,
        collegeName: String,
        phoneNumber: String,
        location: String,
        graduationYear: String,
        careerGoal: String,
        skillsSummary: String,
        privacyAccepted: Boolean
    ) -> Unit,
    onRetrySync: () -> Unit,
    onOpenStreakPopup: () -> Unit,
    onNavigateBack: () -> Unit,
    onSignOut: () -> Unit
) {
    // View vs Edit toggle: automatically open in Edit/Submit mode if incomplete, View mode once saved
    var isEditing by remember(prefs.userId, prefs.profileCompleted) {
        mutableStateOf(!prefs.profileCompleted)
    }

    var nameInput by remember(prefs.userId, prefs.displayName) { mutableStateOf(prefs.displayName) }
    var ageInput by remember(prefs.userId, prefs.age) { mutableStateOf(prefs.age?.toString() ?: "") }
    var gradYearInput by remember(prefs.userId, prefs.graduationYear) { mutableStateOf(prefs.graduationYear) }
    var courseInput by remember(prefs.userId, prefs.course) { mutableStateOf(prefs.course) }
    var collegeInput by remember(prefs.userId, prefs.collegeName) { mutableStateOf(prefs.collegeName) }
    var phoneInput by remember(prefs.userId, prefs.phoneNumber) { mutableStateOf(prefs.phoneNumber) }
    var locationInput by remember(prefs.userId, prefs.location) { mutableStateOf(prefs.location) }
    var careerGoalInput by remember(prefs.userId, prefs.careerGoal) { mutableStateOf(prefs.careerGoal) }
    var skillsInput by remember(prefs.userId, prefs.skillsSummary) { mutableStateOf(prefs.skillsSummary) }
    var privacyAccepted by remember(prefs.userId, prefs.privacyAccepted) { mutableStateOf(prefs.privacyAccepted) }

    var validationError by remember { mutableStateOf<String?>(null) }
    var showFullPrivacySheet by remember { mutableStateOf(false) }

    val completedTasks = roadmapTasks.count { it.id in prefs.completedTaskIds }
    val avatarInitial = nameInput.trim().firstOrNull()?.uppercaseChar()?.toString()
        ?: prefs.displayName.trim().firstOrNull()?.uppercaseChar()?.toString()
        ?: "U"
    val joinedText = prefs.memberSinceMillis?.let {
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(it))
    } ?: "Joined Today"

    fun validateAndSubmit() {
        val cleanName = nameInput.trim()
        val parsedAge = ageInput.trim().toIntOrNull()
        val cleanCourse = courseInput.trim()
        val cleanCollege = collegeInput.trim()
        val cleanPhone = phoneInput.trim()
        val cleanLocation = locationInput.trim()

        when {
            cleanName.isBlank() -> validationError = "Please enter your full name."
            parsedAge == null || parsedAge !in 15..85 ->
                validationError = "Please enter a valid student age between 15 and 85."
            cleanCourse.isBlank() -> validationError = "Please enter your course or degree (e.g., B.Tech CSE, MCA)."
            cleanCollege.isBlank() -> validationError = "Please enter your college or university name."
            cleanPhone.length < 7 -> validationError = "Please enter a valid phone number."
            cleanLocation.isBlank() -> validationError = "Please enter your city or campus location."
            !privacyAccepted -> validationError = "Please review and accept the Student Privacy & Security Policy."
            else -> {
                validationError = null
                onSaveProfile(
                    cleanName,
                    parsedAge,
                    cleanCourse,
                    cleanCollege,
                    cleanPhone,
                    cleanLocation,
                    gradYearInput.trim(),
                    careerGoalInput.trim(),
                    skillsInput.trim(),
                    privacyAccepted
                )
                isEditing = false
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Page Bar (Back on left, title, Streak chip on right — NO Sign Out here!)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("profile_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Dashboard"
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "Student Profile",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEditing) "Edit & submit your details" else "Verified account overview",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenStreakPopup,
                        shape = RoundedCornerShape(14.dp),
                        color = AmberStreak.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, AmberStreak.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("profile_streak_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = AmberStreak,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Day ${prefs.streakDays}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = AmberStreak
                            )
                        }
                    }
                }
            }

            // 1. Account Identity Hero Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.secondary
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = avatarInitial,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = prefs.displayName.ifBlank { nameInput.ifBlank { "ITCrack Learner" } },
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = "Verified Account",
                                        tint = EmeraldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "Aspiring ${prefs.selectedDomain.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (prefs.email.isNotBlank()) {
                                    Text(
                                        text = prefs.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Member since $joinedText • ID ${prefs.userId.take(10)}...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Sync status bar + Edit mode button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when (syncState) {
                                    is ProfileSyncUiState.Synced -> EmeraldAccent.copy(alpha = 0.14f)
                                    is ProfileSyncUiState.Loading -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    is ProfileSyncUiState.Error -> MaterialTheme.colorScheme.errorContainer
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when (syncState) {
                                            is ProfileSyncUiState.Synced -> Icons.Filled.CloudDone
                                            is ProfileSyncUiState.Loading -> Icons.Filled.CloudSync
                                            is ProfileSyncUiState.Error -> Icons.Filled.ErrorOutline
                                        },
                                        contentDescription = null,
                                        tint = if (syncState is ProfileSyncUiState.Error) {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        } else {
                                            EmeraldAccent
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = when (syncState) {
                                            is ProfileSyncUiState.Synced -> if (prefs.profileCompleted) "Cloud Profile Verified" else "Cloud Active • Needs Details"
                                            is ProfileSyncUiState.Loading -> "Syncing profile..."
                                            is ProfileSyncUiState.Error -> syncState.message
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (syncState is ProfileSyncUiState.Error) {
                                TextButton(onClick = onRetrySync) { Text("Retry") }
                            }

                            if (prefs.profileCompleted && !isEditing) {
                                OutlinedButton(
                                    onClick = { isEditing = true },
                                    modifier = Modifier.testTag("profile_edit_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Edit")
                                }
                            }
                        }
                    }
                }
            }

            // 2. Study Metrics Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OverviewTile(
                        label = "Streak",
                        value = "${prefs.streakDays} Days",
                        modifier = Modifier.weight(1f)
                    )
                    OverviewTile(
                        label = "Active Days",
                        value = "${prefs.totalActiveDays}",
                        modifier = Modifier.weight(1f)
                    )
                    OverviewTile(
                        label = "Roadmap",
                        value = "$completedTasks/${roadmapTasks.size}",
                        modifier = Modifier.weight(1f)
                    )
                    OverviewTile(
                        label = "Scorecards",
                        value = "${prefs.savedScorecards.size}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. VIEW MODE vs EDIT/SUBMIT MODE
            if (!isEditing && prefs.profileCompleted) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Personal & Academic Details",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Profile Saved",
                                    tint = EmeraldAccent
                                )
                            }

                            HorizontalDivider()

                            ProfileFieldCardRow(
                                icon = Icons.Filled.Cake,
                                label = "Age",
                                value = prefs.age?.let { "$it years" } ?: "Not set"
                            )
                            ProfileFieldCardRow(
                                icon = Icons.Filled.School,
                                label = "Course / Degree",
                                value = prefs.course
                            )
                            ProfileFieldCardRow(
                                icon = Icons.Filled.AccountBalance,
                                label = "College / University",
                                value = prefs.collegeName
                            )
                            if (prefs.graduationYear.isNotBlank()) {
                                ProfileFieldCardRow(
                                    icon = Icons.Filled.CalendarToday,
                                    label = "Graduation / Year",
                                    value = prefs.graduationYear
                                )
                            }
                            ProfileFieldCardRow(
                                icon = Icons.Filled.Phone,
                                label = "Phone Number (Private)",
                                value = prefs.phoneNumber
                            )
                            ProfileFieldCardRow(
                                icon = Icons.Filled.LocationOn,
                                label = "Location",
                                value = prefs.location
                            )
                            if (prefs.careerGoal.isNotBlank()) {
                                ProfileFieldCardRow(
                                    icon = Icons.Filled.Flag,
                                    label = "Career Goal",
                                    value = prefs.careerGoal
                                )
                            }
                            if (prefs.skillsSummary.isNotBlank()) {
                                ProfileFieldCardRow(
                                    icon = Icons.Filled.Psychology,
                                    label = "Skills",
                                    value = prefs.skillsSummary
                                )
                            }

                            Spacer(Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = { isEditing = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_edit_details_button")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Edit Profile Information")
                            }
                        }
                    }
                }
            } else {
                // EDIT / SUBMIT PROFILE FORM
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (prefs.profileCompleted) "Edit Student Profile" else "Complete Your Student Profile",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "All personal details are stored privately under your verified account.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text("Full Name *") },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_name_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = ageInput,
                                    onValueChange = { raw ->
                                        if (raw.length <= 2 && raw.all { it.isDigit() }) {
                                            ageInput = raw
                                        }
                                    },
                                    label = { Text("Age *") },
                                    placeholder = { Text("21") },
                                    leadingIcon = { Icon(Icons.Filled.Cake, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.45f)
                                        .testTag("profile_age_input")
                                )

                                OutlinedTextField(
                                    value = gradYearInput,
                                    onValueChange = { if (it.length <= 24) gradYearInput = it },
                                    label = { Text("Grad Year") },
                                    placeholder = { Text("2026 / Final Yr") },
                                    leadingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.55f)
                                        .testTag("profile_grad_year_input")
                                )
                            }

                            OutlinedTextField(
                                value = courseInput,
                                onValueChange = { courseInput = it },
                                label = { Text("Course / Degree *") },
                                placeholder = { Text("e.g., B.Tech CSE, BCA, MCA") },
                                leadingIcon = { Icon(Icons.Filled.School, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_course_input")
                            )

                            OutlinedTextField(
                                value = collegeInput,
                                onValueChange = { collegeInput = it },
                                label = { Text("College / University Name *") },
                                placeholder = { Text("e.g., VIT Pune, NIT Trichy") },
                                leadingIcon = { Icon(Icons.Filled.AccountBalance, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_college_input")
                            )

                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { if (it.length <= 20) phoneInput = it },
                                label = { Text("Phone Number *") },
                                placeholder = { Text("+91 98765 43210") },
                                supportingText = { Text("Private PII — visible only to your account") },
                                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_phone_input")
                            )

                            OutlinedTextField(
                                value = locationInput,
                                onValueChange = { locationInput = it },
                                label = { Text("Location (City / Campus) *") },
                                placeholder = { Text("e.g., Pune, Maharashtra") },
                                leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_location_input")
                            )

                            OutlinedTextField(
                                value = careerGoalInput,
                                onValueChange = { if (it.length <= 180) careerGoalInput = it },
                                label = { Text("Target Role / Career Goal") },
                                placeholder = { Text("e.g., Frontend Developer or Salesforce Engineer") },
                                leadingIcon = { Icon(Icons.Filled.Flag, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_career_goal_input")
                            )

                            OutlinedTextField(
                                value = skillsInput,
                                onValueChange = { if (it.length <= 220) skillsInput = it },
                                label = { Text("Key Technical Skills") },
                                placeholder = { Text("e.g., React, Java, SQL, Git, Docker") },
                                leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_skills_input")
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Checkbox(
                                    checked = privacyAccepted,
                                    onCheckedChange = { privacyAccepted = it },
                                    modifier = Modifier.testTag("profile_privacy_checkbox")
                                )
                                Text(
                                    text = "I agree to ITCrack AI's Student Privacy & Security Policy",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            validationError?.let { err ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ErrorOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = err,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (prefs.profileCompleted) {
                                    OutlinedButton(
                                        onClick = { isEditing = false },
                                        modifier = Modifier
                                            .weight(0.35f)
                                            .height(50.dp)
                                            .testTag("cancel_edit_profile_button")
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                                Button(
                                    onClick = ::validateAndSubmit,
                                    enabled = !isSavingProfile,
                                    modifier = Modifier
                                        .weight(if (prefs.profileCompleted) 0.65f else 1f)
                                        .height(50.dp)
                                        .testTag("save_student_profile_button")
                                ) {
                                    if (isSavingProfile) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(Icons.Filled.Save, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Submit & Save Profile")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Student Security & Privacy Policy Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = EmeraldAccent.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.GppGood,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Student Security & Privacy Guarantee",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        SecurityGuaranteeRow(
                            icon = Icons.Filled.LockPerson,
                            text = "Strict UID-scoped Firestore rules block other users from viewing your phone number, college, or resume."
                        )
                        SecurityGuaranteeRow(
                            icon = Icons.Filled.EnhancedEncryption,
                            text = "Encrypted HTTPS/TLS transport, passwordless Google Credential Manager tokens & Firebase App Check enabled."
                        )
                        SecurityGuaranteeRow(
                            icon = Icons.Filled.Policy,
                            text = "Zero student data resale, zero ad trackers, and full ownership of your personal information."
                        )

                        OutlinedButton(
                            onClick = { showFullPrivacySheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_view_privacy_policy_button")
                        ) {
                            Icon(Icons.Filled.Policy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Read Full Privacy & Security Policy")
                        }
                    }
                }
            }

            // 5. Log Out / Sign Out Section AT THE VERY BOTTOM (after all info & security policy)
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.24f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Account Session",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Your study roadmap, streak progress, and student profile remain safely backed up when you sign out.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onSignOut,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Log Out of ITCrack AI", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showFullPrivacySheet) {
        PrivacySecurityPolicySheet(onDismiss = { showFullPrivacySheet = false })
    }
}

@Composable
private fun OverviewTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileFieldCardRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    if (value.isBlank()) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SecurityGuaranteeRow(
    icon: ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EmeraldAccent,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
