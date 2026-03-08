import { mount } from '@vue/test-utils'
import { describe, it, expect, vi } from 'vitest'
import Home from '@/views/Home.vue'
import { getCategories, searchItems } from '@/api/item'

// 模拟API调用
vi.mock('@/api/item', () => ({
  getCategories: vi.fn(),
  searchItems: vi.fn()
}))

describe('Home组件测试', () => {
  it('渲染正确', () => {
    const wrapper = mount(Home)
    expect(wrapper.exists()).toBe(true)
  })

  it('加载分类数据', async () => {
    const mockCategories = [
      { id: 1, name: '电子产品' },
      { id: 2, name: '书籍教材' }
    ]
    ;(getCategories as any).mockResolvedValue(mockCategories)

    const wrapper = mount(Home)
    await wrapper.vm.$nextTick()

    expect(getCategories).toHaveBeenCalled()
  })

  it('加载物品数据', async () => {
    const mockItems = {
      records: [
        {
          id: 1,
          title: '测试物品',
          description: '测试描述',
          pricePerUnit: 100,
          deposit: 500,
          mainImage: '',
          status: 'AVAILABLE',
          campusArea: 'HIGHER',
          rentalType: 'DAILY'
        }
      ],
      total: 1,
      pages: 1
    }
    ;(searchItems as any).mockResolvedValue(mockItems)

    const wrapper = mount(Home)
    await wrapper.vm.$nextTick()

    expect(searchItems).toHaveBeenCalled()
  })

  it('搜索功能', async () => {
    const mockItems = {
      records: [],
      total: 0,
      pages: 0
    }
    ;(searchItems as any).mockResolvedValue(mockItems)

    const wrapper = mount(Home)
    const searchInput = wrapper.find('input')
    await searchInput.setValue('测试')
    await searchInput.trigger('search')

    expect(searchItems).toHaveBeenCalledWith({
      keyword: '测试',
      categoryId: undefined,
      campusArea: undefined,
      rentalType: undefined,
      minPrice: undefined,
      maxPrice: undefined,
      sortBy: 'CREATED_DESC',
      page: 1,
      size: 10
    })
  })
})
