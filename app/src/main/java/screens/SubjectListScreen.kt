//package screens
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun SubjectListScreen() {
//    // Get the list of subjects
//    val subjects = NigerianSubjectsRepository.getSubjects()
//
//    Scaffold(
//        topBar = {
//            SmallTopAppBar(
//                title = {
//                    Text(text = "Nigerian Subjects", fontWeight = FontWeight.Bold)
//                },
//                colors = TopAppBarDefaults.smallTopAppBarColors(
//                    containerColor = Color(0xFF008751), // Nigerian Green
//                    titleContentColor = Color.White
//                )
//            )
//        }
//    ) { paddingValues ->
//        // LazyColumn is the modern way to make a scrolling list (replaces RecyclerView)
//        LazyColumn(
//            contentPadding = paddingValues,
//            modifier = Modifier.fillMaxSize(),
//            verticalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            items(subjects) { subject ->
//                SubjectItem(subject = subject)
//            }
//        }
//    }
//}
//
//@Composable
//fun SubjectItem(subject: Subject) {
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(horizontal = 12.dp, vertical = 4.dp),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
//        colors = CardDefaults.cardColors(containerColor = Color.White)
//    ) {
//        Row(
//            modifier = Modifier
//                .padding(16.dp)
//                .fillMaxWidth(),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            // Number Badge
//            Surface(
//                modifier = Modifier.size(48.dp),
//                shape = MaterialTheme.shapes.small,
//                color = Color(0xFF008751) // Nigerian Green
//            ) {
//                Box(
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = subject.id.toString(),
//                        color = Color.White,
//                        fontSize = 18.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.width(16.dp))
//
//            // Subject Details
//            Column {
//                Text(
//                    text = subject.name,
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.SemiBold,
//                    color = Color.Black
//                )
//                Text(
//                    text = subject.description,
//                    fontSize = 14.sp,
//                    color = Color.Gray
//                )
//            }
//        }
//    }
//}