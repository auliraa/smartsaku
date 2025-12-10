# AI Integration Test Plan

## Setup Required:
1. Replace `"your_openai_api_key_here"` in `build.gradle.kts` with actual OpenAI API key
2. Test various Indonesian expense formats

## Test Cases:

### Basic Parsing
- [x] "beli mie ayam 13000" → Should extract amount: 13000, category: "Makanan & Minuman"
- [x] "transport ojol 25k" → Should extract amount: 25000, category: "Transportasi"
- [x] "belanja bulanan 500.000" → Should extract amount: 500000, category: "Belanja"
- [x] "bayar listrik 150rb" → Should extract amount: 150000, category: "Tagihan"

### Complex Indonesian Expressions
- [ ] "makan sama teman di resto fancy 200ribu"
- [ ] "isi bensin motor 30k"
- [ ] "beli obat batuk di apotek 25rb"
- [ ] "bayar tagihan wifi 300 ribu"

### Edge Cases
- [ ] "kemarin beli makan siang 15k" → Should still extract correctly despite temporal reference
- [ ] "udah bayar parkir 5000 tadi" → Should handle past tense and colloquial terms
- [ ] "gojek ke kantor 18rb" → Should categorize as transport

### Fallback Testing
- [ ] Test with invalid API key → Should fall back to rule-based parsing
- [ ] Test with network issues → Should gracefully handle errors

## Expected AI Improvements:
1. Better categorization of ambiguous items
2. More natural conversational responses
3. Understanding of Indonesian slang and colloquialisms
4. Context-aware parsing (understanding temporal references)
5. Better handling of typos and variations

## Integration Points:
✅ OpenAI API dependency added
✅ AIService interface created
✅ OpenAIService implementation with prompts
✅ ChatViewModel updated with AI + fallback
✅ Error handling implemented