/**
 * 统一处理图片路径的工具函数
 * @param {string} imageUrl - 后端返回的图片路径
 * @returns {string} 处理后的图片路径
 */
export function getImagePath(imageUrl) {
  // 如果没有图片路径，返回默认图片
  if (!imageUrl) {
    return '@/assets/default-product.jpg';
  }
  
  // 根据不同的前缀情况处理图片路径
  if (imageUrl.startsWith('/api/static/images/')) {
    // 已经是完整的路径，直接使用
    return imageUrl;
  } else if (imageUrl.startsWith('/static/images/')) {
    // 需要添加/api前缀
    return `/api${imageUrl}`;
  } else if (imageUrl.startsWith('static/images/')) {
    // 缺少开头的斜杠，需要添加/api/
    return `/api/${imageUrl}`;
  } else if (imageUrl.startsWith('images/')) {
    // 缺少/static/前缀，需要添加/api/static/
    return `/api/static/${imageUrl}`;
  } else if (imageUrl.startsWith('/images/')) {
    // 需要添加/api/static前缀，注意substring(7)是为了去掉"/images/"前缀
    return `/api/static/images${imageUrl.substring(7)}`;
  } else if (imageUrl.startsWith('/')) {
    // 其他以/开头的路径，在前面加上/api/static/images
    return `/api/static/images${imageUrl}`;
  } else {
    // 默认情况，在前面加上/api/static/images/
    return `/api/static/images/${imageUrl}`;
  }
}