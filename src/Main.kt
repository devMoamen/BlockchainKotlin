import java.security.KeyPairGenerator
import java.security.SecureRandom
import java.util.Base64


fun main() {
    // 1. Setup Cryptography (secp256k1 curve)
    val keyGen = KeyPairGenerator.getInstance("EC")
    val random = SecureRandom.getInstance("SHA1PRNG")
    keyGen.initialize(256, random)

    // Create wallets for Bob and Alice
    val bobKeys = keyGen.generateKeyPair()
    val aliceKeys = keyGen.generateKeyPair()

    val bobAddress = Base64.getEncoder().encodeToString(bobKeys.public.encoded)
    val aliceAddress = Base64.getEncoder().encodeToString(aliceKeys.public.encoded)

    // 2. Initialize Blockchain
    val bobCoin = Blockchain()

    println("Starting the miner...")
    // In the beginning, Bob mines a block to get some coins
    bobCoin.minePendingTransactions(bobAddress)
    println("Bob balance: ${bobCoin.getBalanceOfAddress(bobAddress)}")

    // 3. Create and Sign a Transaction
    println("Creating a transaction...")
    val tx1 = Transaction(bobAddress, aliceAddress, 50.0)
    tx1.sign(bobKeys.private, bobKeys.public)

    bobCoin.addTransaction(tx1)

    // 4. Mine the transaction
    println("Mining pending transactions...")
    bobCoin.minePendingTransactions(bobAddress)

    // 5. Check Balances
    println("Balances after mining:")
    println("Bob balance: ${bobCoin.getBalanceOfAddress(bobAddress)}")
    println("Alice balance: ${bobCoin.getBalanceOfAddress(aliceAddress)}")

    // 6. Check Validity
    println("Is blockchain valid ? ${bobCoin.isChainValid()}")
}