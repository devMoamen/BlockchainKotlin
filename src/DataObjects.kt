import com.google.gson.Gson
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Base64
import kotlin.system.measureTimeMillis


//Represents a single transaction in the blockchain
data class Transaction(
    val sender: String = "",
    val recipient: String = "",
    val amount: Double = 0.0,
    val timeStamp: String = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
) {
    var signature: ByteArray? = null

    init {
        // Validate amount is not negative
        require(amount >= 0) { "Transaction amount cannot be negative" }
    }

    fun calculateHash(): String {
        val input = "$sender$recipient$amount$timeStamp"
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun sign(privateKey: PrivateKey, publicKey: PublicKey) {
        // Check if the sender matches the public key
        val publicKeyString = Base64.getEncoder().encodeToString(publicKey.encoded)
        if (publicKeyString != sender) {
            throw IllegalArgumentException("You cannot sign transactions for other wallets!")
        }

        val hashTx = calculateHash()
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(privateKey)
        signature.update(hashTx.toByteArray())
        this.signature = signature.sign()
    }

    fun isValid(): Boolean {
        if (sender.isEmpty()) return true

        if (signature == null || signature?.size == 0) {
            throw IllegalStateException("No signature in this transaction")
        }

        val publicKey = getPublicKeyFromBase64(sender)
        val verifySignature = Signature.getInstance("SHA256withECDSA")
        verifySignature.initVerify(publicKey)
        verifySignature.update(calculateHash().toByteArray())
        return verifySignature.verify(signature)
    }

    private fun getPublicKeyFromBase64(base64String: String): PublicKey {
        val keyBytes = Base64.getDecoder().decode(base64String)
        val keySpec = X509EncodedKeySpec(keyBytes)
        val keyFactory = KeyFactory.getInstance("EC")
        return keyFactory.generatePublic(keySpec)
    }
}

//Represents a single block in the blockchain.

data class Block(
    val transactions: List<Transaction>,
    val previousHash: String = "",
    val timeStamp: String = "",
    var hash: String = "",
    var nonce: Int = 0
) {
    init {
        hash = calculateHash()
    }

    //Calculates SHA-256 hash of the block using all its contents.
    fun calculateHash(): String {
        val jsonTransaction = Gson().toJson(transactions)
        val input = "$previousHash$jsonTransaction$timeStamp$nonce"
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { String.format("%02x", it) }
    }

    //Proof of Work algorithm (POW) : Find a hash that starts with 'difficulty' number of zeros.
    //This requires computational work and prevents spam/attacks.
    fun mineBlock(difficulty: Int) {
        val target = "0".repeat(difficulty)
        println("Mining block...")

        val timeTaken = measureTimeMillis {
            while (!hash.startsWith(target)) {
                nonce++
                hash = calculateHash()

            }
        }

        println("Block mined! Hash: $hash")
        println("Nonce : $nonce")
        println("Block completed in ${timeTaken / 1000} seconds.")
    }


    // Validates all transactions in this block
    fun hasValidTransactions(): Boolean {
        return try {
            transactions.all { it.isValid() }
        } catch (e: Exception) {
            println("Transaction validation error: ${e.message}")
            false
        }
    }
}