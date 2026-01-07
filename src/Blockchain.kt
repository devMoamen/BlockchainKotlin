import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class Blockchain {

    private val chain = mutableListOf<Block>()
    private val pendingTransactions = mutableListOf<Transaction>()
    private val difficulty = 2
    private val miningReward = 100.0

    init {
        // Create the genesis block (first block in chain)
        createGenesisBlock("Start")
    }

    //Creates the first block in the blockchain with no previous hash.
    private fun createGenesisBlock(strType : String): Block {
        val genesisBlock = Block(
            emptyList(),
            "0",
            getTimeStamp()
        )
        genesisBlock.mineBlock(difficulty)
        chain.add(genesisBlock)
        println("Genesis block created! $strType")
        return genesisBlock
    }

    // Creates a genesis block for validation without adding to chain
    private fun createValidationGenesisBlock(): Block {
        val genesisBlock = Block(
            emptyList(),
            "0",
            chain.first().timeStamp // Use same timestamp as original genesis
        )
        // Mine with same nonce to get same hash
        genesisBlock.nonce = chain.first().nonce
        genesisBlock.hash = genesisBlock.calculateHash()
        return genesisBlock
    }

    //Returns the recent block in the chain
    private fun getLatestBlock() = chain.last()
    private fun getTimeStamp() = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

    fun minePendingTransactions(miningRewardAddress: String) {
        val rewardTransaction = Transaction(sender = "", recipient = miningRewardAddress, amount = miningReward)
        pendingTransactions.add(rewardTransaction)

        val block = Block(
            timeStamp = getTimeStamp(),
            transactions = pendingTransactions.toList(),
            previousHash = getLatestBlock().hash
        )
        block.mineBlock(difficulty)

        println("Block successfully mined!")
        chain.add(block)

        pendingTransactions.clear()
    }

    //Adds a new transaction to pending transactions
     fun addTransaction(transaction: Transaction) {
        if (transaction.sender.isEmpty() || transaction.recipient.isEmpty()) {
            println("Sender Or recipient cant be empty")
            return
        }

        if (!transaction.isValid()) {
            println("Cannot add invalid transaction to chain")
            return
        }

        if (transaction.amount <= 0) {
            println("Transaction amount should be higher than 0")
            return
        }

        val walletBalance = getBalanceOfAddress(transaction.sender)
        if (walletBalance < transaction.amount) {
            println("Not enough balance")
            return
        }

        // Get all other pending transactions for the "Sender" wallet
        val pendingTxForWallet = pendingTransactions.filter {
            it.sender == transaction.sender
        }

        if (pendingTxForWallet.isNotEmpty()) {
            val totalPendingAmount = pendingTxForWallet.sumOf { it.amount }
            val totalAmount = totalPendingAmount + transaction.amount

            if (totalAmount > walletBalance) {
                println("Pending transactions for this wallet is higher than its balance.")
                return
            }
        }

        pendingTransactions.add(transaction)
        println("Transaction added: $transaction")
    }

    fun getBalanceOfAddress(address: String): Double {
        var balance = 0.0

        for (block in chain) {
            for (transaction in block.transactions) {
                if (transaction.sender == address) balance -= transaction.amount
                if (transaction.recipient == address) balance += transaction.amount
            }
        }
        println("Balance of address $address: $balance")
        return balance
    }

    //Verifies the integrity of the entire blockchain
    fun isChainValid(): Boolean {
        // Check genesis block
        val realGenesis = createValidationGenesisBlock()
        if (realGenesis.hash != chain.first().hash || realGenesis.previousHash != chain.first().previousHash) return false

        // Check remaining blocks
        for (i in 1..<chain.size) {
            val currentBlock = chain[i]
            val previousBlock = chain[i - 1]

            if (previousBlock.hash != currentBlock.previousHash) return false
            if (!currentBlock.hasValidTransactions()) return false
            if (currentBlock.hash != currentBlock.calculateHash()) return false
        }

        return true
    }
}