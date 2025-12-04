    package com.example.mymemory

    import android.util.Log
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.layout.*;
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.lazy.grid.GridCells;
    import androidx.compose.foundation.lazy.grid.LazyVerticalGrid;
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.material3.Card;
    import androidx.compose.material3.CardDefaults
    import androidx.compose.material3.MaterialTheme;
    import androidx.compose.material3.Text
    import androidx.compose.runtime.*
    import androidx.compose.ui.Alignment;
    import androidx.compose.ui.Modifier;
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.unit.dp;

    @Composable
    fun GameScreen (
        numMoves: Int,
        numPairs: Int,
        totalPairs: Int,
        boardItems: List<String>,
        onItemClick: (Int) -> Unit): Unit
    {
        val
                onItemClick: (Int) -> Unit = { index ->
            Log.d("GameScreen", "Card clicked at index: $index")
            // You can add more logic here if needed (e.g., game logic)
        }


        Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                contentPadding = PaddingValues(8.dp)
            ) {
                items(boardItems.size) { index ->
                    GameCard(item = boardItems[index], onClick = {
                        onItemClick(
                            index
                        )
                    }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondaryContainer).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)){
                InfoCard(
                    text = "Moves: $numMoves",
                    modifier = Modifier.weight(1f)
                )
                InfoCard(
                    text = "Pairs: $numPairs / $totalPairs",
                    modifier = Modifier.weight(1f)
                )
            }
        }

    }

    @Composable
    fun InfoCard(text: String, modifier: Modifier){
        Card(shape = RoundedCornerShape(8.dp), modifier = modifier.height(80.dp)){
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center){
                Text(text=text, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,modifier= Modifier.padding(0.dp))
            }
        }
    }

    @Composable
    fun GameCard(item: String, onClick: ()-> Unit){
        Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.padding(0.dp).fillMaxWidth().aspectRatio(1f).clickable{onClick()}, elevation= CardDefaults.cardElevation(4.dp)){
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ){
                Text(text = item,
                    style = MaterialTheme.typography.titleMedium)
            }
        }
    }



