object KeywordDetector {

    fun detect(text: String, keywords: List<String>): List<String> {
        return keywords.filter { text.contains(it) }
    }
}
