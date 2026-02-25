object TextPreprocessor {

    fun clean(text: String): String {
        return text
            .lowercase()
            .replace(Regex("[^a-z0-9/\\-\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
