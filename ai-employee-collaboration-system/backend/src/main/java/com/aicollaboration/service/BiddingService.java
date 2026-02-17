package com.aicollaboration.service;

import com.aicollaboration.entity.BiddingItems;
import com.aicollaboration.entity.BiddingSources;
import com.aicollaboration.repository.BiddingItemsRepository;
import com.aicollaboration.repository.BiddingSourcesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BiddingService {

    private final BiddingSourcesRepository biddingSourcesRepository;
    private final BiddingItemsRepository biddingItemsRepository;

    public Optional<BiddingSources> findSourceById(UUID id) {
        return biddingSourcesRepository.findById(id);
    }

    public List<BiddingSources> findAllSources() {
        return biddingSourcesRepository.findAll();
    }

    public List<BiddingSources> findActiveSources() {
        return biddingSourcesRepository.findAll().stream()
            .filter(BiddingSources::getIsActive)
            .toList();
    }

    public List<BiddingSources> findSourcesByType(String type) {
        return biddingSourcesRepository.findAll().stream()
            .filter(source -> type.equals(source.getType()))
            .toList();
    }

    public List<BiddingSources> findSourcesByRegion(String region) {
        return biddingSourcesRepository.findAll().stream()
            .filter(source -> region.equals(source.getRegion()))
            .toList();
    }

    @Transactional
    public BiddingSources saveSource(BiddingSources source) {
        return biddingSourcesRepository.save(source);
    }

    @Transactional
    public BiddingSources createSource(BiddingSources source) {
        if (source.getId() == null) {
            source.setId(UUID.randomUUID());
        }
        return biddingSourcesRepository.save(source);
    }

    @Transactional
    public Optional<BiddingSources> updateSource(UUID id, BiddingSources updatedSource) {
        return biddingSourcesRepository.findById(id).map(existing -> {
            if (updatedSource.getName() != null) existing.setName(updatedSource.getName());
            if (updatedSource.getUrl() != null) existing.setUrl(updatedSource.getUrl());
            if (updatedSource.getType() != null) existing.setType(updatedSource.getType());
            if (updatedSource.getRegion() != null) existing.setRegion(updatedSource.getRegion());
            if (updatedSource.getIsActive() != null) existing.setIsActive(updatedSource.getIsActive());
            if (updatedSource.getCrawlConfig() != null) existing.setCrawlConfig(updatedSource.getCrawlConfig());
            if (updatedSource.getLastCrawlAt() != null) existing.setLastCrawlAt(updatedSource.getLastCrawlAt());
            if (updatedSource.getCrawlInterval() != null) existing.setCrawlInterval(updatedSource.getCrawlInterval());
            return biddingSourcesRepository.save(existing);
        });
    }

    @Transactional
    public Optional<BiddingSources> activateSource(UUID id) {
        return biddingSourcesRepository.findById(id).map(source -> {
            source.setIsActive(true);
            return biddingSourcesRepository.save(source);
        });
    }

    @Transactional
    public Optional<BiddingSources> deactivateSource(UUID id) {
        return biddingSourcesRepository.findById(id).map(source -> {
            source.setIsActive(false);
            return biddingSourcesRepository.save(source);
        });
    }

    @Transactional
    public Optional<BiddingSources> updateLastCrawlTime(UUID id, LocalDateTime crawlTime) {
        return biddingSourcesRepository.findById(id).map(source -> {
            source.setLastCrawlAt(crawlTime);
            return biddingSourcesRepository.save(source);
        });
    }

    @Transactional
    public void deleteSourceById(UUID id) {
        biddingSourcesRepository.deleteById(id);
    }

    @Transactional
    public boolean deleteSource(UUID id) {
        if (biddingSourcesRepository.existsById(id)) {
            biddingSourcesRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<BiddingItems> findItemById(UUID id) {
        return biddingItemsRepository.findById(id);
    }

    public List<BiddingItems> findAllItems() {
        return biddingItemsRepository.findAll();
    }

    public List<BiddingItems> findItemsBySourceId(UUID sourceId) {
        return biddingItemsRepository.findAll().stream()
            .filter(item -> sourceId.equals(item.getSourceId()))
            .toList();
    }

    public List<BiddingItems> findUnreadItems() {
        return biddingItemsRepository.findAll().stream()
            .filter(item -> !item.getIsRead())
            .toList();
    }

    public List<BiddingItems> findMatchedItems() {
        return biddingItemsRepository.findAll().stream()
            .filter(BiddingItems::getIsMatched)
            .toList();
    }

    public List<BiddingItems> findItemsByRegion(String region) {
        return biddingItemsRepository.findAll().stream()
            .filter(item -> region.equals(item.getRegion()))
            .toList();
    }

    public List<BiddingItems> findItemsByIndustry(String industry) {
        return biddingItemsRepository.findAll().stream()
            .filter(item -> industry.equals(item.getIndustry()))
            .toList();
    }

    @Transactional
    public BiddingItems saveItem(BiddingItems item) {
        return biddingItemsRepository.save(item);
    }

    @Transactional
    public BiddingItems createItem(BiddingItems item) {
        if (item.getId() == null) {
            item.setId(UUID.randomUUID());
        }
        return biddingItemsRepository.save(item);
    }

    @Transactional
    public BiddingItems ingestBiddingItem(BiddingItems item) {
        if (item.getId() == null) {
            item.setId(UUID.randomUUID());
        }
        
        BiddingItems saved = biddingItemsRepository.save(item);
        analyzeBiddingItemAsync(saved.getId());
        
        return saved;
    }

    @Transactional
    public List<BiddingItems> ingestBiddingItems(List<BiddingItems> items) {
        List<BiddingItems> savedItems = items.stream()
            .peek(item -> {
                if (item.getId() == null) {
                    item.setId(UUID.randomUUID());
                }
            })
            .map(biddingItemsRepository::save)
            .toList();
        
        savedItems.forEach(item -> analyzeBiddingItemAsync(item.getId()));
        
        return savedItems;
    }

    @Transactional
    public Optional<BiddingItems> updateItem(UUID id, BiddingItems updatedItem) {
        return biddingItemsRepository.findById(id).map(existing -> {
            if (updatedItem.getSourceId() != null) existing.setSourceId(updatedItem.getSourceId());
            if (updatedItem.getTitle() != null) existing.setTitle(updatedItem.getTitle());
            if (updatedItem.getProjectName() != null) existing.setProjectName(updatedItem.getProjectName());
            if (updatedItem.getPurchaser() != null) existing.setPurchaser(updatedItem.getPurchaser());
            if (updatedItem.getAgency() != null) existing.setAgency(updatedItem.getAgency());
            if (updatedItem.getBudget() != null) existing.setBudget(updatedItem.getBudget());
            if (updatedItem.getBidType() != null) existing.setBidType(updatedItem.getBidType());
            if (updatedItem.getPublishDate() != null) existing.setPublishDate(updatedItem.getPublishDate());
            if (updatedItem.getDeadline() != null) existing.setDeadline(updatedItem.getDeadline());
            if (updatedItem.getRegion() != null) existing.setRegion(updatedItem.getRegion());
            if (updatedItem.getIndustry() != null) existing.setIndustry(updatedItem.getIndustry());
            if (updatedItem.getUrl() != null) existing.setUrl(updatedItem.getUrl());
            if (updatedItem.getContent() != null) existing.setContent(updatedItem.getContent());
            if (updatedItem.getAiAnalysis() != null) existing.setAiAnalysis(updatedItem.getAiAnalysis());
            if (updatedItem.getIsMatched() != null) existing.setIsMatched(updatedItem.getIsMatched());
            if (updatedItem.getIsRead() != null) existing.setIsRead(updatedItem.getIsRead());
            if (updatedItem.getProjectId() != null) existing.setProjectId(updatedItem.getProjectId());
            return biddingItemsRepository.save(existing);
        });
    }

    @Transactional
    public Optional<BiddingItems> markAsRead(UUID id) {
        return biddingItemsRepository.findById(id).map(item -> {
            item.setIsRead(true);
            return biddingItemsRepository.save(item);
        });
    }

    @Transactional
    public Optional<BiddingItems> markAsMatched(UUID id) {
        return biddingItemsRepository.findById(id).map(item -> {
            item.setIsMatched(true);
            return biddingItemsRepository.save(item);
        });
    }

    @Transactional
    public Optional<BiddingItems> linkToProject(UUID itemId, UUID projectId) {
        return biddingItemsRepository.findById(itemId).map(item -> {
            item.setProjectId(projectId);
            item.setIsMatched(true);
            return biddingItemsRepository.save(item);
        });
    }

    @Transactional
    public void deleteItemById(UUID id) {
        biddingItemsRepository.deleteById(id);
    }

    @Transactional
    public boolean deleteItem(UUID id) {
        if (biddingItemsRepository.existsById(id)) {
            biddingItemsRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean sourceExistsById(UUID id) {
        return biddingSourcesRepository.existsById(id);
    }

    public boolean itemExistsById(UUID id) {
        return biddingItemsRepository.existsById(id);
    }

    public long countSources() {
        return biddingSourcesRepository.count();
    }

    public long countItems() {
        return biddingItemsRepository.count();
    }

    public long countUnreadItems() {
        return findUnreadItems().size();
    }

    public long countMatchedItems() {
        return findMatchedItems().size();
    }

    public void analyzeBiddingItemAsync(UUID itemId) {
        log.info("Starting AI analysis for bidding item: {}", itemId);
        biddingItemsRepository.findById(itemId).ifPresent(item -> {
            String analysis = analyzeWithAI(item);
            boolean isMatched = checkIfMatched(item, analysis);
            
            item.setAiAnalysis(analysis);
            item.setIsMatched(isMatched);
            biddingItemsRepository.save(item);
            
            log.info("AI analysis completed for bidding item: {}", itemId);
        });
    }

    private String analyzeWithAI(BiddingItems item) {
        log.debug("AI Agent placeholder: Analyzing bidding item {}", item.getId());
        return "{\"relevance_score\": 0.85, \"keywords\": [\"software\", \"development\"], \"recommendation\": \"high\"}";
    }

    private boolean checkIfMatched(BiddingItems item, String analysis) {
        log.debug("AI Agent placeholder: Checking if bidding item {} matches criteria", item.getId());
        return Math.random() > 0.5;
    }

    public void crawlBiddingSource(UUID sourceId) {
        biddingSourcesRepository.findById(sourceId).ifPresent(source -> {
            if (!source.getIsActive()) {
                log.warn("Bidding source {} is not active, skipping crawl", sourceId);
                return;
            }
            
            log.info("Starting crawl for bidding source: {}", source.getName());
            List<BiddingItems> crawledItems = performCrawl(source);
            
            if (!crawledItems.isEmpty()) {
                ingestBiddingItems(crawledItems);
                updateLastCrawlTime(sourceId, LocalDateTime.now());
                log.info("Crawled and ingested {} items from source: {}", crawledItems.size(), source.getName());
            } else {
                log.info("No new items found for source: {}", source.getName());
            }
        });
    }

    private List<BiddingItems> performCrawl(BiddingSources source) {
        log.debug("AI Agent placeholder: Crawling bidding source {} from URL: {}", source.getId(), source.getUrl());
        return List.of();
    }

    public void crawlAllActiveSources() {
        List<BiddingSources> activeSources = findActiveSources();
        log.info("Starting crawl for {} active bidding sources", activeSources.size());
        
        for (BiddingSources source : activeSources) {
            try {
                crawlBiddingSource(source.getId());
            } catch (Exception e) {
                log.error("Failed to crawl bidding source: {}", source.getId(), e);
            }
        }
    }
}
