package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.auth.signOut
import com.example.model.Denomination
import com.example.model.MatrimonyProfile
import com.example.model.MaxAgeOption
import com.example.model.SentInterest
import com.example.model.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

enum class GraceMatchTab {
  DISCOVER,
  INTERESTS,
  MY_PROFILES,
}

@Composable
fun GraceMatchScreen(
  viewModel: GraceMatchViewModel,
  onSignedOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val filteredProfilesState by viewModel.filteredProfilesState.collectAsStateWithLifecycle()
  val communityProfilesState by viewModel.communityProfilesState.collectAsStateWithLifecycle()
  val sentInterestsState by viewModel.sentInterestsState.collectAsStateWithLifecycle()
  val sentProfileIds by viewModel.sentProfileIds.collectAsStateWithLifecycle()
  val filters by viewModel.filters.collectAsStateWithLifecycle()
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

  var activeTab by remember { mutableStateOf(GraceMatchTab.DISCOVER) }
  var showCreateSheet by remember { mutableStateOf(false) }
  var editingProfile by remember { mutableStateOf<MatrimonyProfile?>(null) }
  var selectedDetailProfile by remember { mutableStateOf<MatrimonyProfile?>(null) }
  val snackbarHostState = remember { SnackbarHostState() }

  BackHandler(enabled = activeTab != GraceMatchTab.DISCOVER) {
    activeTab = GraceMatchTab.DISCOVER
  }

  LaunchedEffect(viewModel) {
    viewModel.feedbackMessage.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  val sentCount = sentProfileIds.size
  val currentUser = Firebase.auth.currentUser

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp
    val gridColumns = if (maxWidth >= 840.dp) 3 else if (maxWidth >= 600.dp) 2 else 1

    Row(modifier = Modifier.fillMaxSize()) {
      if (useRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier.fillMaxHeight(),
        ) {
          Spacer(modifier = Modifier.height(16.dp))
          GraceMatchTab.entries.forEach { tab ->
            val selected = activeTab == tab
            NavigationRailItem(
              selected = selected,
              onClick = { activeTab = tab },
              icon = {
                TabIcon(tab = tab, selected = selected)
              },
              label = { Text(tabLabel(tab)) },
              modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
            )
          }
        }
      }

      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          GraceMatchTopBar(
            sentCount = sentCount,
            onInterestsClick = { activeTab = GraceMatchTab.INTERESTS },
            onCreateClick = {
              editingProfile = null
              showCreateSheet = true
            },
          )
        },
        bottomBar = {
          if (!useRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              windowInsets = WindowInsets.navigationBars,
            ) {
              GraceMatchTab.entries.forEach { tab ->
                val selected = activeTab == tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { activeTab = tab },
                  icon = { TabIcon(tab = tab, selected = selected) },
                  label = { Text(tabLabel(tab)) },
                  modifier = Modifier.testTag("nav_bar_${tab.name.lowercase()}"),
                )
              }
            }
          }
        },
        floatingActionButton = {
          if (activeTab == GraceMatchTab.DISCOVER || activeTab == GraceMatchTab.MY_PROFILES) {
            ExtendedFloatingActionButton(
              onClick = {
                editingProfile = null
                showCreateSheet = true
              },
              containerColor = MaterialTheme.colorScheme.secondary,
              contentColor = MaterialTheme.colorScheme.onSecondary,
              icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
              text = { Text("Create Profile") },
              modifier = Modifier.testTag("fab_create_profile"),
            )
          }
        },
        modifier = Modifier.weight(1f),
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          contentAlignment = Alignment.TopCenter,
        ) {
          when (activeTab) {
            GraceMatchTab.DISCOVER -> DiscoverContent(
              profilesState = filteredProfilesState,
              filters = filters,
              sentProfileIds = sentProfileIds,
              currentUserId = viewModel.currentUserId,
              columns = gridColumns,
              onDenominationChange = viewModel::setDenominationFilter,
              onCityChange = viewModel::setCityFilter,
              onMaxAgeChange = viewModel::setMaxAgeFilter,
              onResetFilters = viewModel::resetFilters,
              onProfileClick = { selectedDetailProfile = it },
              onToggleInterest = viewModel::toggleInterest,
              onEditProfile = {
                editingProfile = it
                showCreateSheet = true
              },
              onDeleteProfile = viewModel::deleteProfile,
            )

            GraceMatchTab.INTERESTS -> InterestsContent(
              interestsState = sentInterestsState,
              onWithdrawInterest = { interest ->
                val target = MatrimonyProfile(
                  id = interest.targetProfileId,
                  name = interest.targetName,
                  denomination = interest.targetDenomination,
                  city = interest.targetCity,
                  church = interest.targetChurch,
                )
                viewModel.toggleInterest(target)
              },
              onBrowseClick = { activeTab = GraceMatchTab.DISCOVER },
            )

            GraceMatchTab.MY_PROFILES -> MyProfilesContent(
              profilesState = communityProfilesState,
              sentProfileIds = sentProfileIds,
              currentUserId = viewModel.currentUserId,
              userName = currentUser?.displayName ?: "GraceMatch Member",
              userEmail = currentUser?.email.orEmpty(),
              onCreateClick = {
                editingProfile = null
                showCreateSheet = true
              },
              onProfileClick = { selectedDetailProfile = it },
              onToggleInterest = viewModel::toggleInterest,
              onEditProfile = {
                editingProfile = it
                showCreateSheet = true
              },
              onDeleteProfile = viewModel::deleteProfile,
              onSignOutClick = {
                signOut(
                  credentialManager = credentialManager,
                  scope = scope,
                  onSignOutComplete = onSignedOut,
                )
              },
            )
          }
        }
      }
    }
  }

  if (showCreateSheet) {
    CreateEditProfileSheet(
      existingProfile = editingProfile,
      isSaving = isSaving,
      onDismiss = { showCreateSheet = false },
      onSave = { name, age, denomination, church, baptized, city, profession, about ->
        viewModel.saveProfile(
          editingProfileId = editingProfile?.id,
          name = name,
          age = age,
          denomination = denomination,
          church = church,
          baptized = baptized,
          city = city,
          profession = profession,
          about = about,
          onSaved = {
            showCreateSheet = false
            editingProfile = null
          },
        )
      },
    )
  }

  selectedDetailProfile?.let { detail ->
    ProfileDetailSheet(
      profile = detail,
      isInterestSent = sentProfileIds.contains(detail.id),
      onDismiss = { selectedDetailProfile = null },
      onToggleInterest = { viewModel.toggleInterest(detail) },
    )
  }
}

@Composable
private fun GraceMatchTopBar(
  sentCount: Int,
  onInterestsClick: () -> Unit,
  onCreateClick: () -> Unit,
) {
  Surface(
    color = Color(0xFF1E1B4B),
    contentColor = Color.White,
    shadowElevation = 4.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          shape = CircleShape,
          color = Color(0xFFFBBF24),
          modifier = Modifier.size(36.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = "✝",
              style = MaterialTheme.typography.titleMedium,
              color = Color(0xFF1E1B4B),
              fontWeight = FontWeight.Bold,
            )
          }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            maxLines = 1,
          )
          Text(
            text = stringResource(R.string.app_subtitle),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFC7D2FE),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          onClick = onInterestsClick,
          color = Color(0xFF312E81),
          shape = RoundedCornerShape(50),
          modifier = Modifier
            .testTag("interest_count_badge"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Favorite,
              contentDescription = stringResource(R.string.interests_sent_label),
              tint = Color(0xFFFBBF24),
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "$sentCount",
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Surface(
          onClick = onCreateClick,
          color = Color(0xFFFBBF24),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.testTag("top_create_profile_button"),
        ) {
          Text(
            text = "+ Create",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF1E1B4B),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun DiscoverContent(
  profilesState: UiState<List<MatrimonyProfile>>,
  filters: ProfileFilters,
  sentProfileIds: Set<String>,
  currentUserId: String,
  columns: Int,
  onDenominationChange: (Denomination?) -> Unit,
  onCityChange: (String) -> Unit,
  onMaxAgeChange: (MaxAgeOption) -> Unit,
  onResetFilters: () -> Unit,
  onProfileClick: (MatrimonyProfile) -> Unit,
  onToggleInterest: (MatrimonyProfile) -> Unit,
  onEditProfile: (MatrimonyProfile) -> Unit,
  onDeleteProfile: (MatrimonyProfile) -> Unit,
) {
  LazyVerticalGrid(
    columns = GridCells.Fixed(columns),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier
      .widthIn(max = 1080.dp)
      .fillMaxSize(),
  ) {
    item(span = { GridItemSpan(maxLineSpan) }) {
      HeroBannerCard()
    }

    item(span = { GridItemSpan(maxLineSpan) }) {
      FilterPanelCard(
        filters = filters,
        onDenominationChange = onDenominationChange,
        onCityChange = onCityChange,
        onMaxAgeChange = onMaxAgeChange,
        onResetFilters = onResetFilters,
      )
    }

    when (profilesState) {
      is UiState.Loading -> {
        item(span = { GridItemSpan(maxLineSpan) }) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 48.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator()
          }
        }
      }

      is UiState.Error -> {
        item(span = { GridItemSpan(maxLineSpan) }) {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = profilesState.message,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      }

      is UiState.Success -> {
        if (profilesState.data.isEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            EmptyFilterCard(onResetFilters = onResetFilters)
          }
        } else {
          items(items = profilesState.data, key = { it.id }) { profile ->
            ProfileCard(
              profile = profile,
              isInterestSent = sentProfileIds.contains(profile.id),
              isOwnProfile = profile.userId == currentUserId && !profile.starterSample,
              onCardClick = { onProfileClick(profile) },
              onToggleInterest = { onToggleInterest(profile) },
              onEditClick = { onEditProfile(profile) },
              onDeleteClick = { onDeleteProfile(profile) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroBannerCard() {
  Card(
    shape = RoundedCornerShape(22.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(148.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_grace_banner_1796283431034),
        contentDescription = stringResource(R.string.cd_hero_banner),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                Color(0xE61E1B4B),
                Color(0x991E1B4B),
                Color(0x4D1E1B4B),
              )
            )
          )
      )
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(20.dp),
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = stringResource(R.string.hero_title),
          style = MaterialTheme.typography.headlineSmall,
          color = Color.White,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.hero_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFE0E7FF),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterPanelCard(
  filters: ProfileFilters,
  onDenominationChange: (Denomination?) -> Unit,
  onCityChange: (String) -> Unit,
  onMaxAgeChange: (MaxAgeOption) -> Unit,
  onResetFilters: () -> Unit,
) {
  var ageMenuExpanded by remember { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.FilterAlt,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.filter_denomination),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        TextButton(
          onClick = onResetFilters,
          modifier = Modifier.testTag("reset_filters_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.filter_reset),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = filters.denomination == null,
          onClick = { onDenominationChange(null) },
          label = { Text("सभी (All)") },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
          ),
          modifier = Modifier.testTag("filter_denom_all"),
        )
        Denomination.entries.forEach { denom ->
          FilterChip(
            selected = filters.denomination == denom,
            onClick = {
              onDenominationChange(if (filters.denomination == denom) null else denom)
            },
            label = { Text(denom.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.testTag("filter_denom_${denom.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = filters.cityQuery,
          onValueChange = onCityChange,
          label = { Text(stringResource(R.string.filter_city_label)) },
          placeholder = { Text(stringResource(R.string.filter_city_placeholder)) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (filters.cityQuery.isNotEmpty()) {
              IconButton(
                onClick = { onCityChange("") },
                modifier = Modifier.testTag("clear_city_filter_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Clear,
                  contentDescription = stringResource(R.string.cd_clear_city),
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(0.6f)
            .testTag("filter_city_input"),
        )

        Box(modifier = Modifier.weight(0.4f)) {
          OutlinedButton(
            onClick = { ageMenuExpanded = true },
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(56.dp)
              .testTag("filter_max_age_button"),
          ) {
            Column(horizontalAlignment = Alignment.Start) {
              Text(
                text = "अधिकतम उम्र",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
              Text(
                text = filters.maxAge.label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          DropdownMenu(
            expanded = ageMenuExpanded,
            onDismissRequest = { ageMenuExpanded = false },
          ) {
            MaxAgeOption.entries.forEach { option ->
              DropdownMenuItem(
                text = { Text(option.label) },
                onClick = {
                  onMaxAgeChange(option)
                  ageMenuExpanded = false
                },
                modifier = Modifier.testTag("max_age_option_${option.maxAge}"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyFilterCard(onResetFilters: () -> Unit) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(R.string.empty_filtered_profiles),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(14.dp))
      OutlinedButton(
        onClick = onResetFilters,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(48.dp),
      ) {
        Text(stringResource(R.string.filter_reset))
      }
    }
  }
}

@Composable
private fun InterestsContent(
  interestsState: UiState<List<SentInterest>>,
  onWithdrawInterest: (SentInterest) -> Unit,
  onBrowseClick: () -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier
      .widthIn(max = 720.dp)
      .fillMaxSize(),
  ) {
    item {
      Text(
        text = stringResource(R.string.tab_interests_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(bottom = 4.dp),
      )
    }

    when (interestsState) {
      is UiState.Loading -> {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 48.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator()
          }
        }
      }

      is UiState.Error -> {
        item {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = interestsState.message,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      }

      is UiState.Success -> {
        if (interestsState.data.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(22.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_family_connect_1796283433336),
                  contentDescription = stringResource(R.string.cd_family_illustration),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp)),
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                  text = stringResource(R.string.empty_interests_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = stringResource(R.string.empty_interests_subtitle),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                  onClick = onBrowseClick,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.height(48.dp),
                ) {
                  Text(stringResource(R.string.nav_discover))
                }
              }
            }
          }
        } else {
          items(items = interestsState.data, key = { it.id }) { interest ->
            SentInterestCard(
              interest = interest,
              onWithdraw = { onWithdrawInterest(interest) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MyProfilesContent(
  profilesState: UiState<List<MatrimonyProfile>>,
  sentProfileIds: Set<String>,
  currentUserId: String,
  userName: String,
  userEmail: String,
  onCreateClick: () -> Unit,
  onProfileClick: (MatrimonyProfile) -> Unit,
  onToggleInterest: (MatrimonyProfile) -> Unit,
  onEditProfile: (MatrimonyProfile) -> Unit,
  onDeleteProfile: (MatrimonyProfile) -> Unit,
  onSignOutClick: () -> Unit,
) {
  val myProfiles = when (profilesState) {
    is UiState.Success -> profilesState.data.filter {
      it.userId == currentUserId && !it.starterSample
    }
    else -> emptyList()
  }

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier
      .widthIn(max = 720.dp)
      .fillMaxSize(),
  ) {
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = userName,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (userEmail.isNotBlank()) {
              Text(
                text = userEmail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          OutlinedButton(
            onClick = onSignOutClick,
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = MaterialTheme.colorScheme.error,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .height(48.dp)
              .testTag("sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.sign_out))
          }
        }
      }
    }

    item {
      Text(
        text = stringResource(R.string.tab_my_profiles_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    if (myProfiles.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = stringResource(R.string.empty_my_profiles_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.empty_my_profiles_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
              onClick = onCreateClick,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("empty_my_profiles_create_button"),
            ) {
              Text(stringResource(R.string.create_profile_cta))
            }
          }
        }
      }
    } else {
      items(items = myProfiles, key = { it.id }) { profile ->
        ProfileCard(
          profile = profile,
          isInterestSent = sentProfileIds.contains(profile.id),
          isOwnProfile = true,
          onCardClick = { onProfileClick(profile) },
          onToggleInterest = { onToggleInterest(profile) },
          onEditClick = { onEditProfile(profile) },
          onDeleteClick = { onDeleteProfile(profile) },
        )
      }
    }
  }
}

@Composable
private fun TabIcon(tab: GraceMatchTab, selected: Boolean) {
  val icon = when (tab) {
    GraceMatchTab.DISCOVER -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
    GraceMatchTab.INTERESTS -> if (selected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder
    GraceMatchTab.MY_PROFILES -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
  }
  Icon(imageVector = icon, contentDescription = null)
}

@Composable
private fun tabLabel(tab: GraceMatchTab): String = when (tab) {
  GraceMatchTab.DISCOVER -> stringResource(R.string.nav_discover)
  GraceMatchTab.INTERESTS -> stringResource(R.string.nav_interests)
  GraceMatchTab.MY_PROFILES -> stringResource(R.string.nav_my_profiles)
}
