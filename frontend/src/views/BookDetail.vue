<template>
  <div class="book-detail-page">
    <el-card v-loading="loading" class="book-card">
      <template #header>
        <div class="card-header">
          <el-button @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <span class="title">{{ book.title }}</span>
        </div>
      </template>

      <div class="book-info">
        <div class="book-cover">
          <el-image
            :src="book.coverImage || defaultCover"
            :preview-src-list="[book.coverImage || defaultCover]"
            fit="cover"
            class="cover-image"
          >
            <template #placeholder>
              <div class="image-slot">
                <el-icon class="placeholder-icon"><Picture /></el-icon>
              </div>
            </template>
          </el-image>
        </div>
        <div class="book-meta">
          <h2 class="book-title">{{ book.title }}</h2>
          <div class="meta-row">
            <span class="meta-label">作者：</span>
            <span class="meta-value">{{ book.author || '未知' }}</span>
          </div>
          <div class="meta-row">
            <span class="meta-label">出版社：</span>
            <span class="meta-value">{{ book.publisher || '未知' }}</span>
          </div>
          <div class="meta-row">
            <span class="meta-label">分类：</span>
            <span class="meta-value">{{ book.category || '未分类' }}</span>
          </div>
          <div class="meta-row">
            <span class="meta-label">价格：</span>
            <span class="meta-value price">{{ book.price ? `¥${book.price}` : '暂无' }}</span>
          </div>
          <div class="meta-row">
            <span class="meta-label">库存：</span>
            <span class="meta-value" :class="{ 'out-of-stock': book.stock <= 0 }">
              {{ book.stock > 0 ? `${book.stock} 本` : '暂无库存' }}
            </span>
          </div>
          <div class="meta-row rating-row">
            <span class="meta-label">评分：</span>
            <div class="rating-display">
              <span class="star-rating">
                <el-rate
                  v-model="displayRating"
                  disabled
                  show-text
                  text-color="#ff9900"
                  :texts="['极差', '失望', '一般', '满意', '惊喜']"
                />
              </span>
              <span class="review-count">({{ ratingStats.reviewCount || 0 }} 条评论)</span>
            </div>
          </div>
          <div class="action-buttons">
            <el-button
              type="primary"
              @click="handleBorrow"
              :disabled="book.stock <= 0 || isBorrowed"
            >
              {{ isBorrowed ? '已借阅' : '借阅' }}
            </el-button>
          </div>
        </div>
      </div>

      <el-divider />

      <div class="book-description" v-if="book.description">
        <h3>图书简介</h3>
        <p>{{ book.description }}</p>
      </div>
    </el-card>

    <el-card class="review-card">
      <template #header>
        <div class="card-header">
          <span>评论区</span>
          <span class="review-count-header">共 {{ ratingStats.reviewCount || 0 }} 条评论</span>
        </div>
      </template>

      <div v-if="!hasReviewed" class="review-form-section">
        <h4>发表评论</h4>
        <el-form :model="reviewForm" :rules="reviewRules" ref="reviewFormRef" label-width="80px">
          <el-form-item label="评分" prop="rating">
            <div class="rating-input">
              <el-rate
                v-model="reviewForm.rating"
                :max="5"
                show-text
                :texts="['极差', '失望', '一般', '满意', '惊喜']"
                text-color="#ff9900"
              />
            </div>
          </el-form-item>
          <el-form-item label="评论" prop="content">
            <el-input
              v-model="reviewForm.content"
              type="textarea"
              :rows="4"
              placeholder="请输入评论内容（最多1000字）"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitReview" :loading="submitting">
              提交评论
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div v-else class="my-review-section">
        <h4>我的评论</h4>
        <el-card class="my-review-card" shadow="never">
          <div class="review-header">
            <div class="reviewer-info">
              <el-avatar :size="40" class="reviewer-avatar">
                {{ currentUserNickname?.charAt(0) || '用' }}
              </el-avatar>
              <div class="reviewer-meta">
                <span class="reviewer-name">{{ currentUserNickname || '用户' }}</span>
                <span class="review-time">{{ formatTime(myReview.createTime) }}</span>
              </div>
            </div>
            <div class="review-actions">
              <el-button type="danger" size="small" link @click="handleDeleteMyReview">
                删除
              </el-button>
            </div>
          </div>
          <div class="review-rating">
            <el-rate v-model="myReview.rating" disabled />
          </div>
          <div class="review-content" v-if="myReview.content">
            {{ myReview.content }}
          </div>
        </el-card>
        <el-alert type="info" :closable="false" class="review-alert">
          您已对该图书发表过评论，无法重复提交
        </el-alert>
      </div>

      <el-divider />

      <div class="reviews-list">
        <h4>全部评论</h4>
        <div v-if="reviews.length === 0" class="empty-reviews">
          <el-empty description="暂无评论，快来发表第一条评论吧！" />
        </div>
        <div v-else>
          <div v-for="review in reviews" :key="review.id" class="review-item">
            <el-card shadow="never">
              <div class="review-header">
                <div class="reviewer-info">
                  <el-avatar :size="40" class="reviewer-avatar">
                    {{ review.nickname?.charAt(0) || '用' }}
                  </el-avatar>
                  <div class="reviewer-meta">
                    <span class="reviewer-name">{{ review.nickname || '用户' }}</span>
                    <span class="review-time">{{ formatTime(review.createTime) }}</span>
                  </div>
                </div>
                <div class="review-actions" v-if="canDeleteReview(review)">
                  <el-button type="danger" size="small" link @click="handleDeleteReview(review)">
                    删除
                  </el-button>
                </div>
              </div>
              <div class="review-rating">
                <el-rate v-model="review.rating" disabled />
              </div>
              <div class="review-content" v-if="review.content">
                {{ review.content }}
              </div>
            </el-card>
          </div>

          <div class="pagination-section" v-if="reviewPagination.total > reviewPagination.pageSize">
            <el-button
              type="primary"
              plain
              @click="loadMoreReviews"
              :loading="loadingMore"
              :disabled="!hasMoreReviews"
            >
              {{ hasMoreReviews ? '加载更多' : '没有更多了' }}
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Picture } from '@element-plus/icons-vue'
import { bookApi, reviewApi, borrowApi } from '../api'

export default {
  name: 'BookDetailView',
  components: { ArrowLeft, Picture },
  setup() {
    const route = useRoute()
    const router = useRouter()

    const loading = ref(false)
    const submitting = ref(false)
    const loadingMore = ref(false)
    const reviewFormRef = ref(null)

    const book = ref({})
    const ratingStats = ref({ reviewCount: 0, avgRating: null })
    const reviews = ref([])
    const myReview = ref(null)
    const hasReviewed = ref(false)
    const isBorrowed = ref(false)
    const borrowedBookIds = ref(new Set())

    const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTIwIiBoZWlnaHQ9IjE2MCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSIjZjVmNWY1Ii8+PHRleHQgeD0iNTAlIiB5PSI1MCUiIGZvbnQtZmFtaWx5PSJBcmlhbCIgZm9udC1zaXplPSIxNCIgZmlsbD0iIzk5OSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZHk9Ii4zZW0iPuWbvueJh+WKoOi9veWksei0pTwvdGV4dD48L3N2Zz4='

    const reviewForm = reactive({
      rating: 5,
      content: ''
    })

    const reviewRules = {
      rating: [{ required: true, message: '请选择评分', trigger: 'change' }]
    }

    const reviewPagination = reactive({
      pageNum: 1,
      pageSize: 10,
      total: 0
    })

    const hasMoreReviews = computed(() => {
      return reviews.value.length < reviewPagination.total
    })

    const displayRating = computed(() => {
      if (ratingStats.value.avgRating == null) return 0
      return Math.round(ratingStats.value.avgRating)
    })

    const currentUserId = computed(() => {
      const id = localStorage.getItem('userId')
      return id ? parseInt(id) : null
    })

    const currentUserNickname = computed(() => {
      return localStorage.getItem('nickname')
    })

    const isAdmin = computed(() => {
      return localStorage.getItem('role') === '1'
    })

    const goBack = () => {
      router.back()
    }

    const loadBook = async () => {
      const bookId = route.params.id
      if (!bookId) {
        ElMessage.error('图书ID不存在')
        router.push('/home/books')
        return
      }

      loading.value = true
      try {
        const [bookRes, ratingRes, myReviewRes] = await Promise.all([
          bookApi.getBook(bookId),
          bookApi.getBookRating(bookId),
          reviewApi.getMyReview(bookId).catch(() => ({ data: null }))
        ])

        if (bookRes.code === 200) {
          book.value = bookRes.data
        } else {
          ElMessage.error(bookRes.message || '加载图书信息失败')
        }

        if (ratingRes.code === 200) {
          ratingStats.value = ratingRes.data || { reviewCount: 0, avgRating: null }
          reviewPagination.total = ratingStats.value.reviewCount || 0
        }

        if (myReviewRes.code === 200 && myReviewRes.data) {
          myReview.value = myReviewRes.data
          hasReviewed.value = true
        }
      } catch (error) {
        console.error('加载图书信息失败:', error)
        ElMessage.error('加载图书信息失败')
      } finally {
        loading.value = false
      }
    }

    const loadReviews = async (reset = true) => {
      const bookId = route.params.id
      if (!bookId) return

      if (reset) {
        reviewPagination.pageNum = 1
        reviews.value = []
      }

      loadingMore.value = !reset
      try {
        const res = await reviewApi.getReviews({
          bookId,
          pageNum: reviewPagination.pageNum,
          pageSize: reviewPagination.pageSize
        })

        if (res.code === 200) {
          if (reset) {
            reviews.value = res.data.records || []
          } else {
            reviews.value = [...reviews.value, ...(res.data.records || [])]
          }
          reviewPagination.total = res.data.total || 0
        }
      } catch (error) {
        console.error('加载评论失败:', error)
        if (reset) {
          ElMessage.error('加载评论失败')
        }
      } finally {
        loadingMore.value = false
      }
    }

    const loadMoreReviews = () => {
      reviewPagination.pageNum++
      loadReviews(false)
    }

    const loadUserBorrows = async () => {
      try {
        const res = await borrowApi.getMyRecords()
        if (res.code === 200) {
          borrowedBookIds.value = new Set(
            res.data.filter(r => r.status === 0).map(r => r.bookId)
          )
          const bookId = parseInt(route.params.id)
          isBorrowed.value = borrowedBookIds.value.has(bookId)
        }
      } catch (error) {
        console.error('加载借阅记录失败:', error)
      }
    }

    const handleBorrow = async () => {
      try {
        await ElMessageBox.confirm(`确定要借阅《${book.value.title}》吗？`, '借阅确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消'
        })
        const res = await borrowApi.borrow(book.value.id)
        if (res.code === 200) {
          ElMessage.success('借阅成功')
          isBorrowed.value = true
          book.value.stock--
        } else {
          ElMessage.error(res.message || '借阅失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('借阅失败')
        }
      }
    }

    const submitReview = async () => {
      const valid = await reviewFormRef.value.validate().catch(() => false)
      if (!valid) return

      submitting.value = true
      try {
        const res = await reviewApi.createReview({
          bookId: parseInt(route.params.id),
          rating: reviewForm.rating,
          content: reviewForm.content
        })

        if (res.code === 200) {
          ElMessage.success('评论发表成功')
          myReview.value = res.data
          hasReviewed.value = true
          reviewForm.rating = 5
          reviewForm.content = ''
          loadBook()
          loadReviews(true)
        } else {
          ElMessage.error(res.message || '发表评论失败')
        }
      } catch (error) {
        if (error.response && error.response.status === 409) {
          ElMessage.error('您已对该图书发表过评论')
          hasReviewed.value = true
          loadBook()
        } else {
          ElMessage.error('发表评论失败')
        }
      } finally {
        submitting.value = false
      }
    }

    const canDeleteReview = (review) => {
      if (isAdmin.value) return true
      return review.userId === currentUserId.value
    }

    const handleDeleteReview = async (review) => {
      try {
        await ElMessageBox.confirm('确定要删除这条评论吗？', '删除确认', {
          type: 'warning',
          confirmButtonText: '确定',
          cancelButtonText: '取消'
        })
        const res = await reviewApi.deleteReview(review.id)
        if (res.code === 200) {
          ElMessage.success('删除成功')
          loadBook()
          loadReviews(true)
        } else {
          ElMessage.error(res.message || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          if (error.response && error.response.status === 403) {
            ElMessage.error('无权限删除该评论')
          } else {
            ElMessage.error('删除失败')
          }
        }
      }
    }

    const handleDeleteMyReview = async () => {
      if (myReview.value) {
        await handleDeleteReview(myReview.value)
        hasReviewed.value = false
        myReview.value = null
      }
    }

    const formatTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    onMounted(() => {
      loadBook()
      loadReviews(true)
      loadUserBorrows()
    })

    watch(() => route.params.id, () => {
      loadBook()
      loadReviews(true)
      loadUserBorrows()
    })

    return {
      loading,
      submitting,
      loadingMore,
      book,
      ratingStats,
      reviews,
      myReview,
      hasReviewed,
      isBorrowed,
      defaultCover,
      reviewForm,
      reviewRules,
      reviewFormRef,
      reviewPagination,
      hasMoreReviews,
      displayRating,
      currentUserId,
      currentUserNickname,
      isAdmin,
      goBack,
      loadMoreReviews,
      handleBorrow,
      submitReview,
      canDeleteReview,
      handleDeleteReview,
      handleDeleteMyReview,
      formatTime
    }
  }
}
</script>

<style scoped>
.book-detail-page {
  padding: 20px;
}

.book-card,
.review-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header .title {
  font-size: 18px;
  font-weight: bold;
}

.review-count-header {
  font-size: 14px;
  color: #909399;
}

.book-info {
  display: flex;
  gap: 30px;
}

.book-cover {
  flex-shrink: 0;
}

.cover-image {
  width: 160px;
  height: 220px;
  border-radius: 4px;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 160px;
  height: 220px;
  background: #f5f7fa;
  color: #909399;
  font-size: 14px;
}

.placeholder-icon {
  font-size: 40px;
}

.book-meta {
  flex: 1;
}

.book-title {
  margin: 0 0 20px 0;
  font-size: 24px;
  color: #303133;
}

.meta-row {
  margin-bottom: 12px;
  font-size: 14px;
}

.meta-label {
  color: #909399;
}

.meta-value {
  color: #303133;
}

.meta-value.price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 18px;
}

.meta-value.out-of-stock {
  color: #f56c6c;
}

.rating-row {
  display: flex;
  align-items: center;
}

.rating-display {
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-count {
  color: #909399;
  font-size: 13px;
}

.action-buttons {
  margin-top: 20px;
}

.book-description {
  margin-top: 20px;
}

.book-description h3 {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: #303133;
}

.book-description p {
  margin: 0;
  line-height: 1.8;
  color: #606266;
  text-indent: 2em;
}

.review-form-section,
.my-review-section {
  margin-bottom: 20px;
}

.review-form-section h4,
.my-review-section h4,
.reviews-list h4 {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #303133;
}

.rating-input {
  display: flex;
  align-items: center;
}

.my-review-card {
  margin-bottom: 15px;
  background: #fafafa;
}

.review-alert {
  margin-top: 10px;
}

.review-item {
  margin-bottom: 15px;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.reviewer-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.reviewer-avatar {
  background: #409eff;
  color: #fff;
}

.reviewer-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.reviewer-name {
  font-weight: 500;
  color: #303133;
}

.review-time {
  font-size: 12px;
  color: #909399;
}

.review-rating {
  margin-bottom: 8px;
}

.review-content {
  line-height: 1.6;
  color: #606266;
  white-space: pre-wrap;
}

.empty-reviews {
  padding: 40px 0;
}

.pagination-section {
  text-align: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .book-info {
    flex-direction: column;
    align-items: center;
  }

  .book-meta {
    width: 100%;
  }
}
</style>
