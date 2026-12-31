package id.monopolyku.indonesia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Navy = Color(0xFF14213D)
private val Teal = Color(0xFF00A896)
private val Gold = Color(0xFFFFC857)
private val Bg = Color(0xFFF3F6FB)

data class Player(
    val name: String,
    val color: Color,
    var money: Int = 15_000_000,
    var position: Int = 0,
    var bankrupt: Boolean = false,
    var jailTurns: Int = 0
)

data class Tile(
    val name: String,
    val type: String,
    val price: Int = 0,
    val rent: Int = 0,
    val color: Color = Color.LightGray
)

private val tiles = listOf(
    Tile("START", "start", color = Gold),
    Tile("Bandung", "property", 500_000, 80_000, Color(0xFF8ECAE6)),
    Tile("Dana Umum", "community"),
    Tile("Yogyakarta", "property", 700_000, 100_000, Color(0xFF8ECAE6)),
    Tile("Pajak Kota", "tax", 0, 500_000),
    Tile("Stasiun Gambir", "station", 1_000_000, 150_000, Color(0xFFBDB2FF)),
    Tile("Surabaya", "property", 900_000, 130_000, Color(0xFFFFADAD)),
    Tile("Kesempatan", "chance"),
    Tile("Malang", "property", 800_000, 110_000, Color(0xFFFFADAD)),
    Tile("Semarang", "property", 850_000, 120_000, Color(0xFFFFADAD)),
    Tile("Penjara / Aman", "jail"),
    Tile("Medan", "property", 800_000, 110_000, Color(0xFFFFD6A5)),
    Tile("Dana Umum", "community"),
    Tile("Makassar", "property", 950_000, 140_000, Color(0xFFFFD6A5)),
    Tile("Palembang", "property", 900_000, 130_000, Color(0xFFFFD6A5)),
    Tile("Stasiun Bandung", "station", 1_000_000, 150_000, Color(0xFFBDB2FF)),
    Tile("Jakarta", "property", 1_500_000, 220_000, Color(0xFFB7E4C7)),
    Tile("Kesempatan", "chance"),
    Tile("Bogor", "property", 1_000_000, 150_000, Color(0xFFB7E4C7)),
    Tile("Depok", "property", 1_100_000, 160_000, Color(0xFFB7E4C7)),
    Tile("Parkir Gratis", "parking"),
    Tile("Lombok", "property", 1_200_000, 180_000, Color(0xFFFFC6FF)),
    Tile("Dana Umum", "community"),
    Tile("Labuan Bajo", "property", 1_500_000, 220_000, Color(0xFFFFC6FF)),
    Tile("Bali", "property", 2_000_000, 300_000, Color(0xFFFFC6FF)),
    Tile("Stasiun Surabaya", "station", 1_000_000, 150_000, Color(0xFFBDB2FF)),
    Tile("Raja Ampat", "property", 2_500_000, 380_000, Color(0xFF90DBF4)),
    Tile("Papua", "property", 1_800_000, 260_000, Color(0xFF90DBF4)),
    Tile("Kesempatan", "chance"),
    Tile("Borobudur", "property", 2_200_000, 330_000, Color(0xFF90DBF4)),
    Tile("Masuk Penjara", "gotojail"),
    Tile("Danau Toba", "property", 1_700_000, 250_000, Color(0xFFFFE5A5)),
    Tile("Dana Umum", "community"),
    Tile("Bromo", "property", 1_900_000, 280_000, Color(0xFFFFE5A5)),
    Tile("Monas", "property", 2_300_000, 350_000, Color(0xFFFFE5A5)),
    Tile("Stasiun Yogyakarta", "station", 1_000_000, 150_000, Color(0xFFBDB2FF)),
    Tile("Taman Nasional", "property", 2_000_000, 300_000, Color(0xFFB7E4C7)),
    Tile("Kesempatan", "chance"),
    Tile("Kota Wisata", "property", 2_400_000, 360_000, Color(0xFFB7E4C7)),
    Tile("Pajak Mewah", "tax", 0, 750_000)
)

class MonopolyGame {
    val players = mutableStateListOf(
        Player("Pemain 1", Color(0xFFE63946)),
        Player("Pemain 2", Color(0xFF277DA1)),
        Player("Pemain 3", Color(0xFF2A9D8F)),
        Player("Pemain 4", Color(0xFFF4A261))
    )
    val owners = mutableStateListOf<Int?>().apply { repeat(40) { add(null) } }
    val houses = mutableStateListOf<Int>().apply { repeat(40) { add(0) } }
    var current by mutableIntStateOf(0)
    var dice1 by mutableIntStateOf(1)
    var dice2 by mutableIntStateOf(1)
    var message by mutableStateOf("Selamat datang! Giliran Pemain 1.")
    var pendingBuy by mutableIntStateOf(-1)
    var gameOver by mutableStateOf(false)

    private fun nextPlayer() {
        repeat(4) {
            current = (current + 1) % 4
            if (!players[current].bankrupt) return
        }
        gameOver = true
    }

    fun roll() {
        if (gameOver || pendingBuy >= 0) return
        val p = players[current]
        if (p.jailTurns > 0) {
            p.jailTurns--
            message = "${p.name} masih di penjara. Giliran dilewati."
            nextPlayer()
            return
        }
        dice1 = Random.nextInt(1, 7)
        dice2 = Random.nextInt(1, 7)
        val steps = dice1 + dice2
        val old = p.position
        p.position = (p.position + steps) % 40
        if (p.position < old) {
            p.money += 2_000_000
            message = "${p.name} melewati START dan mendapat Rp2.000.000."
        } else message = "${p.name} maju $steps petak."
        land(p)
    }

    private fun land(p: Player) {
        val index = p.position
        val tile = tiles[index]
        when (tile.type) {
            "property", "station" -> {
                val owner = owners[index]
                if (owner == null) {
                    pendingBuy = index
                    message += " ${tile.name} belum dimiliki. Beli seharga ${rupiah(tile.price)}?"
                } else if (owner != current) {
                    val due = tile.rent + houses[index] * 100_000
                    p.money -= due
                    players[owner].money += due
                    message += " Bayar sewa ${rupiah(due)} kepada ${players[owner].name}."
                    checkBankruptcy(current)
                    if (!p.bankrupt) nextPlayer()
                } else {
                    message += " Kamu berada di properti milikmu."
                    nextPlayer()
                }
            }
            "tax" -> {
                p.money -= tile.rent
                message += " Bayar pajak ${rupiah(tile.rent)}."
                checkBankruptcy(current)
                if (!p.bankrupt) nextPlayer()
            }
            "gotojail" -> {
                p.position = 10
                p.jailTurns = 1
                message += " Masuk penjara dan melewatkan satu giliran."
                nextPlayer()
            }
            "chance", "community" -> {
                val amount = listOf(-400_000, -200_000, 300_000, 500_000, 800_000).random()
                p.money += amount
                message += if (amount >= 0) " Kartu memberi ${rupiah(amount)}." else " Kartu meminta ${rupiah(-amount)}."
                checkBankruptcy(current)
                if (!p.bankrupt) nextPlayer()
            }
            else -> {
                message += " ${tile.name}."
                nextPlayer()
            }
        }
    }

    fun buy() {
        val index = pendingBuy
        if (index < 0) return
        val p = players[current]
        val tile = tiles[index]
        if (p.money >= tile.price) {
            p.money -= tile.price
            owners[index] = current
            message = "${p.name} membeli ${tile.name}."
        } else message = "Uang tidak cukup untuk membeli ${tile.name}."
        pendingBuy = -1
        nextPlayer()
    }

    fun skipBuy() {
        pendingBuy = -1
        message = "${players[current].name} tidak membeli properti."
        nextPlayer()
    }

    fun build() {
        val p = players[current]
        val index = p.position
        if (owners[index] == current && tiles[index].type == "property" &&
            houses[index] < 5 && p.money >= 500_000) {
            p.money -= 500_000
            houses[index] = houses[index] + 1
            message = "${p.name} membangun ${if (houses[index] == 5) "hotel" else "rumah"} di ${tiles[index].name}."
        } else {
            message = "Bangun hanya di properti milik sendiri. Biaya Rp500.000."
        }
    }

    fun checkBankruptcy(index: Int) {
        if (players[index].money < 0) {
            players[index].bankrupt = true
            players[index].money = 0
            message += " ${players[index].name} bangkrut!"
            if (players.count { !it.bankrupt } <= 1) gameOver = true
        }
    }

    fun restart() {
        players.forEach {
            it.money = 15_000_000
            it.position = 0
            it.bankrupt = false
            it.jailTurns = 0
        }
        for (i in 0 until 40) { owners[i] = null; houses[i] = 0 }
        current = 0; pendingBuy = -1; gameOver = false
        dice1 = 1; dice2 = 1
        message = "Permainan baru dimulai. Giliran Pemain 1."
    }
}

private fun rupiah(value: Int): String = "Rp" + "%,d".format(value).replace(',', '.')

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MonopolyApp() }
    }
}

@Composable
fun MonopolyApp() {
    val game = remember { MonopolyGame() }
    var started by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Teal, secondary = Gold, background = Bg, surface = Color.White
    )) {
        if (!started) {
            Column(
                Modifier.fillMaxSize().background(Navy).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🇮🇩", fontSize = 48.sp)
                Text("MONOPOLYKU", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
                Text("INDONESIA", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                Text("Jelajahi Indonesia, bangun kerajaan properti, dan jadilah pemain terkaya!", color = Color.White, textAlign = TextAlign.Center)
                Spacer(Modifier.height(30.dp))
                Button(onClick = { started = true }, colors = ButtonDefaults.buttonColors(containerColor = Teal)) {
                    Text("MULAI PERMAINAN", fontWeight = FontWeight.Bold)
                }
                Text("4 pemain • Offline • Bahasa Indonesia", color = Color.LightGray, fontSize = 12.sp, modifier = Modifier.padding(top = 20.dp))
            }
        } else {
            GameScreen(game)
        }
    }
}

@Composable
fun GameScreen(game: MonopolyGame) {
    val player = game.players[game.current]
    Column(
        Modifier.fillMaxSize().background(Bg).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("MONOPOLYKU 🇮🇩", color = Navy, fontWeight = FontWeight.Black, fontSize = 20.sp)
                Text("Edisi Indonesia • 4 pemain", color = Color.Gray, fontSize = 11.sp)
            }
            IconButton(onClick = { game.restart() }) { Icon(Icons.Default.Refresh, "Mulai ulang") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            game.players.forEachIndexed { index, p ->
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = if (index == game.current) Color(0xFFE1F5F2) else Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(7.dp)) {
                        Text("● ${p.name.takeLast(1)}", color = p.color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(rupiah(p.money), color = Navy, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(if (p.bankrupt) "Bangkrut" else "Petak ${p.position}", color = Color.Gray, fontSize = 9.sp)
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PAPAN PERMAINAN", fontWeight = FontWeight.Bold, color = Navy, fontSize = 12.sp)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    userScrollEnabled = true,
                    contentPadding = PaddingValues(3.dp)
                ) {
                    items(tiles.indices.toList()) { index ->
                        val tile = tiles[index]
                        val owner = game.owners[index]
                        val occupants = game.players.filter { !it.bankrupt && it.position == index }
                        Column(
                            Modifier.padding(2.dp).height(68.dp).fillMaxWidth()
                                .border(1.dp, Color(0xFFD9E0EA), RoundedCornerShape(7.dp))
                                .background(tile.color.copy(alpha = 0.55f), RoundedCornerShape(7.dp))
                                .clickable { game.message = "${tile.name}: ${if (tile.price > 0) "Harga ${rupiah(tile.price)}, sewa ${rupiah(tile.rent)}" else tile.type}" }
                                .padding(3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(tile.name, fontSize = 8.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 9.sp)
                            if (owner != null) Text("Milik P${owner + 1}", fontSize = 7.sp, color = game.players[owner].color, fontWeight = FontWeight.Bold)
                            if (game.houses[index] > 0) Text(if (game.houses[index] == 5) "🏨" else "🏠".repeat(game.houses[index]), fontSize = 8.sp)
                            if (occupants.isNotEmpty()) Text(occupants.joinToString("") { "●" }, color = Navy, fontSize = 9.sp)
                        }
                    }
                }
                Text("Petak yang dipilih pemain ditandai titik warna.", fontSize = 9.sp, color = Color.Gray)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (game.gameOver) "PERMAINAN SELESAI" else "GILIRAN: ${player.name.uppercase()}", color = Gold, fontWeight = FontWeight.Black)
                Text("🎲  ${game.dice1}  +  ${game.dice2}  =  ${game.dice1 + game.dice2}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(game.message, color = Color.White, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 6.dp))
                if (game.pendingBuy >= 0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { game.buy() }) { Text("Beli") }
                        OutlinedButton(onClick = { game.skipBuy() }) { Text("Lewati") }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { game.roll() }, enabled = !game.gameOver) {
                            Icon(Icons.Default.Casino, null); Spacer(Modifier.width(5.dp)); Text("LEMPAR DADU")
                        }
                        OutlinedButton(onClick = { game.build() }, enabled = !game.gameOver) {
                            Icon(Icons.Default.Home, null); Text("Bangun")
                        }
                    }
                }
                if (game.gameOver) {
                    val winner = game.players.filter { !it.bankrupt }.maxByOrNull { it.money }
                    Text("🏆 Pemenang: ${winner?.name ?: "Belum ada"}", color = Gold, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { game.restart() }) { Text("Main Lagi", color = Color.White) }
                }
            }
        }
    }
}
