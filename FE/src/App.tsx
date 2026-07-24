import {useCallback, useEffect, useMemo, useState} from 'react';
import {Link, Navigate, Route, Routes, useNavigate, useParams, useSearchParams} from 'react-router-dom';
import {useMutation, useQuery, useQueryClient} from '@tanstack/react-query';
import {zodResolver} from '@hookform/resolvers/zod';
import {useForm} from 'react-hook-form';
import {z} from 'zod';
import {
    Bike,
    Heart,
    LogOut,
    Menu,
    MessageSquare,
    Plus,
    Search,
    Send,
    ShieldCheck,
    UserRound,
    Upload
} from 'lucide-react';
import {toast} from 'sonner';
import {
    adminApi,
    authApi,
    chatApi,
    disputeApi,
    fileApi,
    inspectionApi,
    listingApi,
    lookupApi,
    notificationApi,
    orderApi,
    paymentApi,
    reviewApi,
    shippingApi,
    violationApi,
    wishlistApi
} from './api';
import {errorMessage} from './lib/errors';
import {assetUrl} from './api/client';
import {useSession} from './store/session';
import {useConversationSocket} from './hooks/useConversationSocket';
import {useTheme} from './store/theme';
import type {
    BicycleCondition,
    Id,
    Inspection,
    InspectionResult,
    Listing,
    ListingInput,
    MediaType,
    Message,
    Order,
    PageResponse,
    Review as SellerReview,
    UserRole
} from './types/api';

const roleName: Record<UserRole, string> = {
    BUYER: 'Người mua',
    SELLER: 'Người bán',
    INSPECTOR: 'Kiểm định viên',
    ADMIN: 'Quản trị viên'
};
const money = (value: number) => new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
    maximumFractionDigits: 0
}).format(value);

function Guard({children, allow}: { children: React.ReactNode; allow?: UserRole[] }) {
    const user = useSession((s) => s.user);
    if (!user) return <Navigate to="/login" replace/>;
    return allow && !allow.includes(user.role) ? <Navigate to="/403" replace/> : <>{children}</>;
}

function Shell({children}: { children: React.ReactNode }) {
    const {user, clear} = useSession();
    const theme = useTheme((state) => state.theme);
    const toggleTheme = useTheme((state) => state.toggle);
    const navigate = useNavigate();
    const [open, setOpen] = useState(false);
    const unread = useQuery({
        queryKey: ['notifications-unread'],
        queryFn: notificationApi.unread,
        enabled: Boolean(user),
        refetchInterval: 30000
    });
    const unreadCount = unread.data?.count ?? 0;
    const productLink = [['Sản phẩm', '/']];
    const links = user?.role === 'SELLER' ? [...productLink, ['Tin của tôi', '/seller/listings'], ['Đăng tin', '/listings/new'], ['Đơn hàng', '/orders'], ['Kiểm định', '/inspections'], ['Tin nhắn', '/chat']] : user?.role === 'ADMIN' ? [...productLink, ['Quản trị', '/admin'], ['Duyệt tin', '/admin/listings'], ['Báo cáo', '/admin/reports'], ['Tranh chấp', '/admin/disputes'], ['Danh mục', '/admin/catalog']] : user?.role === 'INSPECTOR' ? [...productLink, ['Kiểm định', '/inspections'], ['Việc có sẵn', '/inspections/available']] : user?.role === 'BUYER' ? [...productLink, ['Yêu thích', '/wishlist'], ['Đơn hàng', '/orders'], ['Kiểm định', '/inspections'], ['Tin nhắn', '/chat']] : productLink;
    return <div className={theme}>
        <header><Link className="brand" to="/"><Bike size={25}/> VeloMarket</Link>
            <button className="mobile" onClick={() => setOpen(!open)}><Menu/></button>
            <nav className={open ? 'open' : ''}>{links.map(([label, path]) => <Link key={path}
                                                                                    to={path}>{label}</Link>)}
                <button onClick={toggleTheme}>{theme === 'light' ? 'Tối' : 'Sáng'}</button>
                {user ? <><Link to="/notifications">Thông báo{unreadCount ? ` (${unreadCount})` : ''}</Link><Link
                    to="/profile"><UserRound size={17}/>{user.fullName}</Link>
                    <button onClick={() => {
                        clear();
                        navigate('/');
                    }}><LogOut size={17}/>Đăng xuất
                    </button>
                </> : <Link className="button" to="/login">Đăng nhập</Link>}</nav>
        </header>
        <main>{children}</main>
        <footer>VeloMarket · Chợ xe đạp thể thao đã qua sử dụng</footer>
    </div>;
}

function Home() {
    const user = useSession((state) => state.user);
    const [keyword, setKeyword] = useState('');
    const [brandId, setBrandId] = useState('');
    const [categoryId, setCategoryId] = useState('');
    const [minPrice, setMinPrice] = useState('');
    const [maxPrice, setMaxPrice] = useState('');
    const [page, setPage] = useState(0);
    const [sort, setSort] = useState<'newest' | 'price-low' | 'price-high'>('newest');
    const lookups = useQuery({
        queryKey: ['home-lookups'],
        queryFn: async () => Promise.all([lookupApi.brands(), lookupApi.categories()])
    });
    const query = useQuery({
        queryKey: ['listings', keyword, brandId, categoryId, minPrice, maxPrice, page],
        queryFn: () => listingApi.search({
            keyword: keyword || undefined,
            brandId: brandId || undefined,
            categoryId: categoryId || undefined,
            minPrice: minPrice || undefined,
            maxPrice: maxPrice || undefined,
            page,
            size: 12
        })
    });
    const items = useMemo(() => [...(query.data?.content ?? [])].filter((item) => item.status === 'ACTIVE').sort((a, b) => sort === 'price-low' ? a.price - b.price : sort === 'price-high' ? b.price - a.price : Date.parse(b.createdAt) - Date.parse(a.createdAt)), [query.data?.content, sort]);
    return <section>
        <div className="hero"><p className="eyebrow">MARKETPLACE ĐÁNG TIN CẬY</p><h1>Tìm chiếc xe hợp với hành trình của
            bạn.</h1><p>Chỉ hiển thị sản phẩm đã được duyệt, chưa bán và chưa bị ẩn.</p>
            <div className="search"><Search/><input value={keyword} onChange={(e) => {
                setKeyword(e.target.value);
                setPage(0);
            }} placeholder="Tìm theo tên xe, hãng, model…"/></div>
        </div>
        <Header title="Tin đang bán" action={user?.role === 'SELLER' ?
            <Link className="button ghost" to="/listings/new"><Plus size={17}/>Đăng tin</Link> : undefined}/>
        <div className="actions"><select value={brandId} onChange={(event) => {
            setBrandId(event.target.value);
            setPage(0);
        }}>
            <option value="">Tất cả hãng</option>
            {lookups.data?.[0].map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
        </select><select value={categoryId} onChange={(event) => {
            setCategoryId(event.target.value);
            setPage(0);
        }}>
            <option value="">Tất cả danh mục</option>
            {lookups.data?.[1].map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}</select><input
            type="number" min="0" value={minPrice} onChange={(event) => {
            setMinPrice(event.target.value);
            setPage(0);
        }} placeholder="Giá từ"/><input type="number" min="0" value={maxPrice} onChange={(event) => {
            setMaxPrice(event.target.value);
            setPage(0);
        }} placeholder="Giá đến"/><select value={sort} onChange={(event) => setSort(event.target.value as typeof sort)}>
            <option value="newest">Mới nhất</option>
            <option value="price-low">Giá thấp đến cao</option>
            <option value="price-high">Giá cao đến thấp</option>
        </select></div>
        {query.isLoading ? <GridSkeleton/> : query.isError ? <Retry retry={query.refetch}/> : <>
            <div className="grid">{items.map((item) => <ListingCard key={item.id} listing={item}/>)}</div>
            {items.length === 0 &&
                <Empty title="Chưa có tin phù hợp" text="Điều chỉnh bộ lọc hoặc thử lại sau."/>}{query.data &&
            <div className="actions">
                <button className="button ghost" disabled={page === 0} onClick={() => setPage(page - 1)}>Trang trước
                </button>
                <span>Trang {page + 1}/{Math.max(query.data.totalPages, 1)}</span>
                <button className="button ghost" disabled={query.data.last} onClick={() => setPage(page + 1)}>Trang
                    sau
                </button>
            </div>}</>}</section>
}

function ListingCard({listing}: { listing: Listing }) {
    const image = listing.media.find((item) => item.thumbnail)?.mediaUrl ?? listing.media[0]?.mediaUrl;
    return <Link className="card listing" to={`/listings/${listing.id}`}>
        <div className="cover">{image ? <img src={assetUrl(image)} alt={listing.title}/> :
            <Bike size={42}/>}<span>{listing.inspected ? 'Đã kiểm định' : listing.status}</span></div>
        <div><p className="muted">{listing.bicycle.brandName} · {listing.bicycle.modelName}</p><h3>{listing.title}</h3>
            <strong>{money(listing.price)}</strong><p className="muted">{listing.location}</p></div>
    </Link>
}

function ListingDetail() {
    const {id = ''} = useParams();
    const user = useSession((s) => s.user);
    const listing = useQuery({queryKey: ['listing', id], queryFn: () => listingApi.get(id)});
    const reviews = useQuery({
        queryKey: ['seller-reviews', listing.data?.sellerId],
        queryFn: () => reviewApi.bySeller(listing.data?.sellerId ?? '', {page: 0, size: 5}),
        enabled: Boolean(listing.data?.sellerId)
    });
    const wish = useMutation({
        mutationFn: () => wishlistApi.add(id),
        onSuccess: () => toast.success('Đã thêm vào yêu thích'),
        onError: showError
    });
    if (listing.isLoading) return <GridSkeleton/>;
    if (!listing.data) return <Retry retry={listing.refetch}/>;
    const item = listing.data;
    const image = item.media.find((media) => media.thumbnail)?.mediaUrl ?? item.media[0]?.mediaUrl;
    const reviewItems = reviews.data?.content ?? [];
    const averageRating = reviewItems.length ? reviewItems.reduce((total, review) => total + review.rating, 0) / reviewItems.length : 0;
    return <section className="detail">
        <div className="gallery">{image ? <img src={assetUrl(image)} alt={item.title}/> : <Bike size={80}/>}</div>
        <article><p className="eyebrow">{item.categoryName ?? 'XE ĐẠP'}</p><h1>{item.title}</h1>
            <h2>{money(item.price)}</h2><p>{item.description}</p>
            <dl><Info label="Trạng thái" value={item.status === 'ACTIVE' ? 'Đang bán' : item.status}/><Info
                label="Tình trạng" value={item.bicycle.condition}/><Info label="Khung"
                                                                         value={`${item.bicycle.frameMaterial} · ${item.bicycle.frameSize}`}/><Info
                label="Phanh" value={item.bicycle.brakeType}/><Info label="Địa điểm" value={item.location}/><Info
                label="Người bán" value={item.sellerName}/><Info label="Đánh giá"
                                                                 value={reviewItems.length ? `${averageRating.toFixed(1)}/5 từ ${reviews.data?.totalElements ?? reviewItems.length} đánh giá` : 'Chưa có đánh giá'}/>
            </dl>
            <div className="actions">{user?.role === 'BUYER' && item.status === 'ACTIVE' && <><Link className="button"
                                                                                                    to={`/checkout?listingId=${item.id}&price=${item.price}`}>Mua
                xe</Link>
                <button className="button ghost" onClick={() => wish.mutate()}><Heart size={18}/>Yêu thích</button>
                <Link className="button ghost" to={`/report?listingId=${item.id}`}>Báo cáo</Link><Link
                    className="button ghost" to={`/chat?recipient=${item.sellerId}&listing=${item.id}`}>Nhắn người
                    bán</Link></>}</div>
            {reviewItems.length > 0 && <section className="workflow"><Header title="Đánh giá người bán"/>
                <div className="table">{reviewItems.map((review: SellerReview) => <div className="table-row"
                                                                                       key={review.id}>
                    <span>{review.rating}/5 sao</span><span>{review.comment ?? 'Không có nhận xét'}</span><small>{new Date(review.createdAt).toLocaleDateString('vi-VN')}</small>
                </div>)}</div>
            </section>}</article>
    </section>
}

const authSchema = z.object({
    fullName: z.string().optional(),
    email: z.string().email(),
    password: z.string().min(8),
    role: z.enum(['BUYER', 'SELLER'])
});
type AuthInput = z.infer<typeof authSchema>;

function Auth({register = false}: { register?: boolean }) {
    const navigate = useNavigate();
    const setSession = useSession((s) => s.setSession);
    const form = useForm<AuthInput>({
        resolver: zodResolver(authSchema),
        defaultValues: {fullName: '', email: '', password: '', role: 'BUYER'}
    });
    const submit = useMutation({
        mutationFn: (input: AuthInput) => {
            if (register && !input.fullName?.trim()) throw new Error('Vui lòng nhập họ và tên.');
            return register ? authApi.register({
                ...input,
                fullName: input.fullName ?? ''
            }) : authApi.login({email: input.email, password: input.password});
        }, onSuccess: (response) => {
            setSession(response.accessToken, response.user);
            navigate('/');
            toast.success('Đăng nhập thành công');
        }, onError: showError
    });
    return <section className="auth">
        <form onSubmit={form.handleSubmit((data) => submit.mutate(data))}><p className="eyebrow">VELOMARKET</p>
            <h1>{register ? 'Tạo tài khoản' : 'Chào mừng trở lại'}</h1>{register &&
                <Field label="Họ và tên" error={form.formState.errors.fullName?.message}><input
                    required {...form.register('fullName')}/></Field>}<Field label="Email"
                                                                             error={form.formState.errors.email?.message}><input
                type="email" {...form.register('email')}/></Field><Field label="Mật khẩu"
                                                                         error={form.formState.errors.password?.message}><input
                type="password" {...form.register('password')}/></Field>{register &&
                <Field label="Vai trò"><select {...form.register('role')}>
                    <option value="BUYER">Người mua</option>
                    <option value="SELLER">Người bán</option>
                </select></Field>}
            <button className="button"
                    disabled={submit.isPending}>{submit.isPending ? 'Đang xử lý…' : register ? 'Đăng ký' : 'Đăng nhập'}</button>
            <p className="muted">{register ? 'Đã có tài khoản? ' : 'Chưa có tài khoản? '}<Link
                to={register ? '/login' : '/register'}>{register ? 'Đăng nhập' : 'Đăng ký'}</Link></p></form>
    </section>
}

interface ListingFormValues {
    title: string;
    description: string;
    price: number;
    location: string;
    categoryId: number;
    modelName: string;
    brandId: number;
    frameSize: string;
    frameMaterial: string;
    wheelSize: string;
    color: string;
    brakeType: string;
    condition: BicycleCondition;
    negotiable: boolean
}

function ListingForm() {
    const navigate = useNavigate();
    const lookups = useQuery({
        queryKey: ['lookups'],
        queryFn: async () => Promise.all([lookupApi.brands(), lookupApi.categories()])
    });
    const [files, setFiles] = useState<File[]>([]);
    const form = useForm<ListingFormValues>({
        defaultValues: {
            title: '',
            description: '',
            price: 0,
            location: '',
            categoryId: 0,
            modelName: '',
            brandId: 0,
            frameSize: '',
            frameMaterial: '',
            wheelSize: '',
            color: '',
            brakeType: '',
            condition: 'GOOD',
            negotiable: false
        }
    });
    const create = useMutation({
        mutationFn: async (value: ListingFormValues) => {
            const urls = await Promise.all(files.map((file) => fileApi.upload(file)));
            if (!urls.length) throw new Error('Cần tải lên ít nhất một ảnh hoặc tệp.');
            const payload: ListingInput = {
                title: value.title,
                description: value.description,
                price: Number(value.price),
                negotiable: value.negotiable,
                location: value.location,
                categoryId: Number(value.categoryId),
                bicycle: {
                    brandId: Number(value.brandId),
                    modelName: value.modelName,
                    frameSize: value.frameSize,
                    frameMaterial: value.frameMaterial,
                    wheelSize: value.wheelSize,
                    color: value.color,
                    brakeType: value.brakeType,
                    condition: value.condition
                },
                media: urls.map((item, index) => ({
                    mediaUrl: item.url,
                    mediaType: 'IMAGE',
                    displayOrder: index,
                    thumbnail: index === 0
                }))
            };
            return listingApi.create(payload);
        }, onSuccess: (item) => {
            toast.success('Đã tạo tin, chờ duyệt');
            navigate(`/listings/${item.id}`);
        }, onError: showError
    });
    if (lookups.isLoading) return <GridSkeleton/>;
    return <section><Header title="Đăng tin bán xe"/>
        <form className="form-grid" onSubmit={form.handleSubmit((value) => create.mutate(value))}><Field
            label="Tiêu đề"><input required {...form.register('title')}/></Field><Field label="Giá"><input required
                                                                                                           type="number"
                                                                                                           min="1" {...form.register('price', {valueAsNumber: true})}/></Field><Field
            label="Danh mục"><select required {...form.register('categoryId', {valueAsNumber: true})}>
            <option value="">Chọn danh mục</option>
            {lookups.data?.[1].map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
        </select></Field><Field label="Hãng xe"><select required {...form.register('brandId', {valueAsNumber: true})}>
            <option value="">Chọn hãng</option>
            {lookups.data?.[0].map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
        </select></Field><Field label="Model"><input required {...form.register('modelName')}/></Field><Field
            label="Tình trạng"><select {...form.register('condition')}>
            <option>NEW</option>
            <option>LIKE_NEW</option>
            <option>GOOD</option>
            <option>FAIR</option>
            <option>NEED_REPAIR</option>
        </select></Field><Field label="Kích thước khung"><input required {...form.register('frameSize')}/></Field><Field
            label="Chất liệu khung"><input required {...form.register('frameMaterial')}/></Field><Field
            label="Kích cỡ bánh"><input required {...form.register('wheelSize')}/></Field><Field label="Màu sắc"><input
            required {...form.register('color')}/></Field><Field label="Loại phanh"><input
            required {...form.register('brakeType')}/></Field><Field label="Địa điểm"><input
            required {...form.register('location')}/></Field><Field label="Mô tả"><textarea
            required {...form.register('description')}/></Field><Field label="Ảnh/tệp (upload trước khi tạo)"><input
            type="file" multiple accept="image/*,video/mp4,application/pdf"
            onChange={(event) => setFiles(Array.from(event.target.files ?? []))}/><small>{files.length} tệp đã
            chọn</small></Field><label className="check"><input type="checkbox" {...form.register('negotiable')}/> Có
            thương lượng</label>
            <button className="button" disabled={create.isPending}><Upload
                size={17}/>{create.isPending ? 'Đang tải lên…' : 'Tạo tin'}</button>
        </form>
    </section>
}

function MyListings() {
    const client = useQueryClient();
    const data = useQuery({queryKey: ['my-listings'], queryFn: () => listingApi.mine({page: 0, size: 50})});
    const hide = useMutation({
        mutationFn: listingApi.hide, onSuccess: () => {
            toast.success('Đã ẩn tin');
            void client.invalidateQueries({queryKey: ['my-listings']});
        }, onError: showError
    });
    return <section><Header title="Tin của tôi"
                            action={<Link className="button" to="/listings/new">Đăng tin</Link>}/>{data.isLoading ?
        <GridSkeleton/> : <div className="grid">{data.data?.content.map((listing) => <div key={listing.id}><ListingCard
            listing={listing}/>
            <div className="actions"><Link className="button ghost" to={`/listings/${listing.id}/edit`}>Sửa
                tin</Link>{listing.status === 'ACTIVE' &&
                <button className="button ghost" onClick={() => hide.mutate(listing.id)}>Ẩn tin</button>}</div>
        </div>)}</div>}</section>
}

function ListingEdit() {
    const {id = ''} = useParams();
    const navigate = useNavigate();
    const lookups = useQuery({
        queryKey: ['lookups'],
        queryFn: async () => Promise.all([lookupApi.brands(), lookupApi.categories()])
    });
    const listing = useQuery({queryKey: ['listing', id], queryFn: () => listingApi.get(id)});
    const [files, setFiles] = useState<File[]>([]);
    const form = useForm<ListingFormValues>({
        defaultValues: {
            title: '',
            description: '',
            price: 0,
            location: '',
            categoryId: 0,
            modelName: '',
            brandId: 0,
            frameSize: '',
            frameMaterial: '',
            wheelSize: '',
            color: '',
            brakeType: '',
            condition: 'GOOD',
            negotiable: false
        }
    });
    useEffect(() => {
        if (listing.data) form.reset({
            title: listing.data.title,
            description: listing.data.description,
            price: listing.data.price,
            location: listing.data.location,
            categoryId: listing.data.categoryId,
            modelName: listing.data.bicycle.modelName,
            brandId: listing.data.bicycle.brandId,
            frameSize: listing.data.bicycle.frameSize,
            frameMaterial: listing.data.bicycle.frameMaterial,
            wheelSize: listing.data.bicycle.wheelSize,
            color: listing.data.bicycle.color,
            brakeType: listing.data.bicycle.brakeType,
            condition: listing.data.bicycle.condition,
            negotiable: listing.data.negotiable
        });
    }, [form, listing.data]);
    const save = useMutation({
        mutationFn: async (value: ListingFormValues) => {
            if (!listing.data) throw new Error('Không tìm thấy listing');
            const uploaded = files.length ? await Promise.all(files.map((file) => fileApi.upload(file))) : [];
            const payload: ListingInput = {
                title: value.title,
                description: value.description,
                price: Number(value.price),
                negotiable: value.negotiable,
                location: value.location,
                categoryId: Number(value.categoryId),
                bicycle: {
                    ...listing.data.bicycle,
                    brandId: Number(value.brandId),
                    modelName: value.modelName,
                    frameSize: value.frameSize,
                    frameMaterial: value.frameMaterial,
                    wheelSize: value.wheelSize,
                    color: value.color,
                    brakeType: value.brakeType,
                    condition: value.condition
                },
                media: uploaded.length ? uploaded.map((item, index) => ({
                    mediaUrl: item.url,
                    mediaType: 'IMAGE',
                    displayOrder: index,
                    thumbnail: index === 0
                })) : listing.data.media
            };
            return listingApi.update(id, payload);
        }, onSuccess: (item) => {
            toast.success('Đã cập nhật tin');
            navigate(`/listings/${item.id}`);
        }, onError: showError
    });
    if (listing.isLoading || lookups.isLoading) return <GridSkeleton/>;
    if (!listing.data) return <Retry retry={listing.refetch}/>;
    return <section><Header title="Sửa tin đăng"/>
        <form className="form-grid" onSubmit={form.handleSubmit((value) => save.mutate(value))}><Field
            label="Tiêu đề"><input required {...form.register('title')}/></Field><Field label="Giá"><input required
                                                                                                           type="number"
                                                                                                           min="1" {...form.register('price', {valueAsNumber: true})}/></Field><Field
            label="Danh mục"><select required {...form.register('categoryId', {valueAsNumber: true})}>
            <option value="">Chọn danh mục</option>
            {lookups.data?.[1].map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
        </select></Field><Field label="Hãng xe"><select required {...form.register('brandId', {valueAsNumber: true})}>
            <option value="">Chọn hãng</option>
            {lookups.data?.[0].map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
        </select></Field><Field label="Model"><input required {...form.register('modelName')}/></Field><Field
            label="Tình trạng"><select {...form.register('condition')}>
            <option>NEW</option>
            <option>LIKE_NEW</option>
            <option>GOOD</option>
            <option>FAIR</option>
            <option>NEED_REPAIR</option>
        </select></Field><Field label="Kích thước khung"><input required {...form.register('frameSize')}/></Field><Field
            label="Chất liệu khung"><input required {...form.register('frameMaterial')}/></Field><Field
            label="Kích cỡ bánh"><input required {...form.register('wheelSize')}/></Field><Field label="Màu sắc"><input
            required {...form.register('color')}/></Field><Field label="Loại phanh"><input
            required {...form.register('brakeType')}/></Field><Field label="Địa điểm"><input
            required {...form.register('location')}/></Field><Field label="Mô tả"><textarea
            required {...form.register('description')}/></Field><Field label="Ảnh/tệp mới"><input type="file" multiple
                                                                                                  accept="image/*,video/mp4,application/pdf"
                                                                                                  onChange={(event) => setFiles(Array.from(event.target.files ?? []))}/><small>{files.length ? `${files.length} tệp mới đã chọn` : `Giữ ${listing.data.media.length} tệp hiện tại nếu không chọn mới`}</small></Field><label
            className="check"><input type="checkbox" {...form.register('negotiable')}/> Có thương lượng</label>
            <button className="button" disabled={save.isPending}><Upload
                size={17}/>{save.isPending ? 'Đang lưu…' : 'Lưu thay đổi'}</button>
        </form>
    </section>
}

function Orders() {
    const data = useQuery({queryKey: ['orders'], queryFn: () => orderApi.mine({page: 0, size: 50})});
    return <section><Header title="Đơn hàng"/>{data.isLoading ? <GridSkeleton/> : <OrderTable page={data.data}/>}
    </section>
}

function OrderDetail() {
    const {id = ''} = useParams();
    const client = useQueryClient();
    const user = useSession((state) => state.user);
    const order = useQuery({queryKey: ['order', id], queryFn: () => orderApi.get(id)});
    const payments = useQuery({
        queryKey: ['payments', id],
        queryFn: () => paymentApi.byOrder(id),
        enabled: Boolean(id)
    });
    const action = useMutation({
        mutationFn: (name: 'processing' | 'delivered' | 'complete' | 'cancel') => orderApi.action(id, name),
        onSuccess: () => {
            void client.invalidateQueries({queryKey: ['order', id]});
            void client.invalidateQueries({queryKey: ['orders']});
            toast.success('Đã cập nhật đơn hàng');
        },
        onError: showError
    });
    const decision = useMutation({
        mutationFn: (accepted: boolean) => orderApi.decision(id, {accepted}),
        onSuccess: () => void client.invalidateQueries({queryKey: ['order', id]}),
        onError: showError
    });
    if (!order.data) return <Retry retry={order.refetch}/>;
    const item = order.data;
    const sellerCanDecide = item.status === 'PENDING' || item.status === 'DEPOSIT_PAID';
    const buyerCanPay = item.status === 'PENDING';
    return <section><Header title={`Đơn ${item.orderCode}`}/>
        <div className="metric">
            <span>{item.listingTitle}</span><strong>{money(item.agreedPrice)} · {item.status}</strong><p>Giao
            nhận: {item.deliveryMethod} {item.deliveryAddress ?? ''}</p></div>
        <div className="actions">{user?.role === 'SELLER' && <>{sellerCanDecide && <>
            <button className="button" onClick={() => decision.mutate(true)}>Chấp nhận</button>
            <button className="button ghost" onClick={() => decision.mutate(false)}>Từ chối</button>
        </>}{item.status === 'SELLER_CONFIRMED' &&
            <button className="button" onClick={() => action.mutate('processing')}>Bắt đầu xử
                lý</button>}{item.status === 'PROCESSING' &&
            <button className="button" onClick={() => action.mutate('delivered')}>Xác nhận đã
                giao</button>}</>}{user?.role === 'BUYER' && <>{buyerCanPay &&
            <Link className="button" to={`/payment?orderId=${id}`}>Thanh toán đặt
                cọc</Link>}{(item.status === 'PENDING' || item.status === 'DEPOSIT_PENDING') &&
            <button className="button ghost" onClick={() => action.mutate('cancel')}>Hủy
                đơn</button>}{item.status === 'DELIVERED' &&
            <button className="button" onClick={() => action.mutate('complete')}>Xác nhận hoàn
                tất</button>}{item.status === 'COMPLETED' &&
            <Link className="button ghost" to={`/review?orderId=${id}`}>Đánh giá</Link>}<Link className="button ghost"
                                                                                              to={`/disputes/new?orderId=${id}`}>Khiếu
            nại</Link></>}</div>
        <h2>Lịch sử thanh toán</h2>{payments.data?.map((payment) => <div className="metric" key={payment.id}>
            <span>{payment.transactionCode} · {payment.status}</span><strong>{money(payment.amount)}</strong></div>)}
    </section>
}

function Checkout() {
    const query = new URLSearchParams(location.search);
    const listingId = query.get('listingId') ?? '';
    const price = Number(query.get('price') ?? 0);
    const navigate = useNavigate();
    const [city, setCity] = useState('');
    const [method, setMethod] = useState('STANDARD_SHIPPING');
    const quote = useQuery({
        queryKey: ['shipping', city, method],
        queryFn: () => shippingApi.quote(city, method),
        enabled: city.length > 1
    });
    const create = useMutation({
        mutationFn: () => orderApi.create({
            listingId,
            depositAmount: price,
            deliveryMethod: method,
            deliveryAddress: city
        }), onSuccess: (order) => navigate(`/orders/${order.id}`), onError: showError
    });
    return <section><Header title="Tạo đơn hàng"/>
        <div className="form-grid"><Field label="Phương thức giao nhận"><select value={method}
                                                                                onChange={(event) => setMethod(event.target.value)}>
            <option>PICKUP</option>
            <option>STANDARD_SHIPPING</option>
            <option>EXPRESS_SHIPPING</option>
        </select></Field><Field label="Tỉnh/thành nhận hàng"><input value={city}
                                                                    onChange={(event) => setCity(event.target.value)}/></Field>{quote.data &&
            <div className="metric"><span>Phí vận chuyển: {money(quote.data.fee)}</span><strong>Dự
                kiến: {quote.data.estimatedDeliveryDate}</strong></div>}
            <button className="button" onClick={() => create.mutate()} disabled={create.isPending || !listingId}>Tạo
                đơn
            </button>
        </div>
    </section>
}

function Payment() {
    const orderId = new URLSearchParams(location.search).get('orderId') ?? '';
    const navigate = useNavigate();
    const create = useMutation({
        mutationFn: async () => {
            const payment = await paymentApi.create(orderId, {paymentType: 'DEPOSIT', paymentMethod: 'MOCK'});
            return payment.checkoutUrl ? paymentApi.mockComplete(payment.id, true) : payment;
        }, onSuccess: (payment) => {
            toast.success(`Thanh toán ${payment.status === 'SUCCESS' ? 'thành công' : 'đã được tạo'}: ${payment.transactionCode}`);
            navigate(`/orders/${orderId}`);
        }, onError: showError
    });
    return <section><Header title="Thanh toán"/><p>Khởi tạo và xác nhận giao dịch đặt cọc trong môi trường phát
        triển.</p>
        <button className="button" disabled={!orderId || create.isPending}
                onClick={() => create.mutate()}>{create.isPending ? 'Đang thanh toán…' : 'Thanh toán đặt cọc'}</button>
    </section>
}

function Chat() {
    const [params] = useSearchParams();
    const recipient = params.get('recipient') ?? '';
    const listingId = params.get('listing') ?? undefined;
    const targetKey = `${recipient}:${listingId ?? ''}`;
    const user = useSession((state) => state.user);
    const client = useQueryClient();
    const [conversationId, setConversationId] = useState<Id>();
    const [content, setContent] = useState('');
    const [autoCreateKey, setAutoCreateKey] = useState('');
    const conversations = useQuery({queryKey: ['conversations'], queryFn: chatApi.list});
    const selectedConversation = conversations.data?.find((item) => item.id === conversationId);
    const existingConversation = conversations.data?.find((item) => (!listingId || item.listingId === listingId) && (!recipient || item.participants.some((participant) => participant.userId === recipient)));
    const messages = useQuery({
        queryKey: ['messages', conversationId],
        queryFn: () => chatApi.messages(conversationId ?? '', {page: 0, size: 50}),
        enabled: Boolean(conversationId)
    });
    const receive = useCallback((message: Message) => {
        client.setQueryData<PageResponse<Message>>(['messages', message.conversationId], (page) => {
            const current = page ?? {content: [], page: 0, size: 50, totalElements: 0, totalPages: 1, last: true};
            return current.content.some((item) => item.id === message.id) ? current : {
                ...current,
                content: [...current.content, message],
                totalElements: current.totalElements + 1
            };
        });
        void client.invalidateQueries({queryKey: ['conversations']});
    }, [client]);
    useConversationSocket(conversationId, receive);
    const create = useMutation({
        mutationFn: () => chatApi.create({recipientUserId: recipient, listingId}),
        onSuccess: (value) => {
            setConversationId(value.id);
            void client.invalidateQueries({queryKey: ['conversations']});
        },
        onError: showError
    });
    useEffect(() => {
        if (existingConversation && conversationId !== existingConversation.id) setConversationId(existingConversation.id);
    }, [conversationId, existingConversation]);
    useEffect(() => {
        if (!recipient || existingConversation || conversations.isLoading || create.isPending || autoCreateKey === targetKey) return;
        setAutoCreateKey(targetKey);
        create.mutate();
    }, [autoCreateKey, conversations.isLoading, create, existingConversation, recipient, targetKey]);
    const send = useMutation({
        mutationFn: () => chatApi.send(conversationId ?? '', {
            content: content.trim(),
            messageType: 'TEXT'
        }), onSuccess: (message) => {
            receive(message);
            setContent('');
        }, onError: showError
    });
    const messageItems = [...(messages.data?.content ?? [])].sort((a, b) => Date.parse(a.sentAt) - Date.parse(b.sentAt));
    const title = selectedConversation?.listingTitle ? `Hội thoại: ${selectedConversation.listingTitle}` : 'Hội thoại';
    return <section><Header title={title}/>{conversations.isLoading ? <GridSkeleton/> : <div className="chat-shell">
        <aside className="conversation-list">
            <div className="conversation-list-head"><MessageSquare size={18}/><b>Tin nhắn</b></div>
            {conversations.data?.map((item) => {
                const partnerNames = item.participants.filter((participant) => participant.userId !== user?.id).map((participant) => participant.fullName).join(', ') || 'Người tham gia';
                return <button className={item.id === conversationId ? 'active' : ''} key={item.id}
                               onClick={() => setConversationId(item.id)}>
                    <span>{item.listingTitle ?? 'Hội thoại'}</span><small>{partnerNames}</small></button>;
            })}{conversations.data?.length === 0 && <p className="muted">Chưa có hội thoại nào.</p>}</aside>
        <div className="chat-panel">{create.isPending &&
            <p className="muted">Đang mở hội thoại...</p>}{!conversationId ?
            <Empty title="Chọn hội thoại" text="Người bán có thể mở Tin nhắn để xem và trả lời người mua."/> : <>
                <div className="message-list">{messages.isLoading ?
                    <p className="muted">Đang tải tin nhắn...</p> : messageItems.length ? messageItems.map((message) =>
                            <p className={message.senderId === user?.id ? 'mine' : ''} key={message.id}>
                                <b>{message.senderName}</b><span>{message.content}</span></p>) :
                        <p className="muted">Chưa có tin nhắn. Hãy bắt đầu trao đổi.</p>}</div>
                <form className="chat-compose" onSubmit={(event) => {
                    event.preventDefault();
                    if (content.trim() && conversationId) send.mutate();
                }}><input value={content} onChange={(event) => setContent(event.target.value)}
                          placeholder="Nhập tin nhắn"/>
                    <button className="button" disabled={!content.trim() || send.isPending}><Send
                        size={17}/>{send.isPending ? 'Đang gửi...' : 'Gửi'}</button>
                </form>
            </>}</div>
    </div>}</section>
}

function Inspections({available = false}: { available?: boolean }) {
    const client = useQueryClient();
    const user = useSession((state) => state.user);
    const [selected, setSelected] = useState<Inspection>();
    const [scheduledDate, setScheduledDate] = useState('');
    const [summary, setSummary] = useState('');
    const [score, setScore] = useState(8);
    const [result, setResult] = useState<InspectionResult>('PASSED');
    const [componentName, setComponentName] = useState('');
    const [conditionDescription, setConditionDescription] = useState('');
    const [reportFile, setReportFile] = useState<File>();
    const data = useQuery({
        queryKey: [available ? 'available-inspections' : 'inspections'],
        queryFn: () => available ? inspectionApi.available({page: 0, size: 50}) : inspectionApi.mine({
            page: 0,
            size: 50
        })
    });
    const refresh = () => void client.invalidateQueries({queryKey: [available ? 'available-inspections' : 'inspections']});
    const accept = useMutation({
        mutationFn: (id: Id) => inspectionApi.action(id, 'accept'), onSuccess: () => {
            refresh();
            toast.success('Đã nhận yêu cầu. Mở Kiểm định để tiếp tục.');
        }, onError: showError
    });
    const schedule = useMutation({
        mutationFn: () => inspectionApi.schedule(selected?.id ?? '', {scheduledDate: new Date(scheduledDate).toISOString()}),
        onSuccess: (item) => {
            setSelected(item);
            refresh();
            toast.success('Đã đặt lịch kiểm định');
        },
        onError: showError
    });
    const start = useMutation({
        mutationFn: () => inspectionApi.action(selected?.id ?? '', 'start'),
        onSuccess: (item) => {
            setSelected(item);
            refresh();
            toast.success('Đã bắt đầu kiểm định');
        },
        onError: showError
    });
    const submitReport = useMutation({
        mutationFn: async () => {
            const reportFileUrl = reportFile ? (await fileApi.upload(reportFile)).url : undefined;
            return inspectionApi.report(selected?.id ?? '', {
                overallScore: score,
                result,
                summary,
                reportFileUrl,
                details: [{componentName, score, conditionDescription, issueFound: false}]
            });
        }, onSuccess: () => {
            setSelected(undefined);
            refresh();
            toast.success('Đã nộp báo cáo. Yêu cầu đã hoàn tất.');
        }, onError: showError
    });
    return <section><Header title={available ? 'Yêu cầu kiểm định có sẵn' : 'Kiểm định'}
                            action={!available && user?.role !== 'INSPECTOR' ?
                                <Link className="button" to="/inspections/new">Yêu cầu kiểm
                                    định</Link> : undefined}/>{data.isLoading ? <GridSkeleton/> :
        <div className="table">{data.data?.content.map((item) => <div className="table-row" key={item.id}>
            <span>{item.listingTitle}</span><span>{item.status}</span>{available ?
            <button className="button" onClick={() => accept.mutate(item.id)}>Nhận
                việc</button> : user?.role === 'INSPECTOR' && item.status !== 'COMPLETED' &&
            <button className="button ghost" onClick={() => setSelected(item)}>Xử lý</button>}
        </div>)}</div>}{selected && user?.role === 'INSPECTOR' && <section className="workflow"><Header
        title={`Kiểm định: ${selected.listingTitle}`}/>{selected.status === 'ASSIGNED' &&
        <div className="form-grid"><Field label="Lịch kiểm định"><input type="datetime-local" value={scheduledDate}
                                                                        onChange={(event) => setScheduledDate(event.target.value)}/></Field>
            <button className="button" disabled={!scheduledDate || schedule.isPending}
                    onClick={() => schedule.mutate()}>Đặt lịch
            </button>
        </div>}{selected.status === 'SCHEDULED' && <div className="form-grid"><p>Đã lên
        lịch: {selected.scheduledDate ? new Date(selected.scheduledDate).toLocaleString('vi-VN') : ''}</p>
        <button className="button" disabled={start.isPending} onClick={() => start.mutate()}>Bắt đầu kiểm định</button>
    </div>}{selected.status === 'INSPECTING' &&
        <div className="form-grid"><Field label="Điểm tổng"><input type="number" min="0" max="10" value={score}
                                                                   onChange={(event) => setScore(Number(event.target.value))}/></Field><Field
            label="Kết quả"><select value={result}
                                    onChange={(event) => setResult(event.target.value as InspectionResult)}>
            <option>PASSED</option>
            <option>CONDITIONALLY_PASSED</option>
            <option>FAILED</option>
        </select></Field><Field label="Bộ phận"><input value={componentName}
                                                       onChange={(event) => setComponentName(event.target.value)}/></Field><Field
            label="Mô tả tình trạng"><input value={conditionDescription}
                                            onChange={(event) => setConditionDescription(event.target.value)}/></Field><Field
            label="Tóm tắt"><textarea value={summary}
                                      onChange={(event) => setSummary(event.target.value)}/></Field><Field
            label="PDF báo cáo"><input type="file" accept="application/pdf"
                                       onChange={(event) => setReportFile(event.target.files?.[0])}/></Field>
            <button className="button"
                    disabled={!summary || !componentName || !conditionDescription || submitReport.isPending}
                    onClick={() => submitReport.mutate()}>Nộp báo cáo
            </button>
        </div>}</section>}</section>
}

function InspectionRequest() {
    const navigate = useNavigate();
    const listings = useQuery({
        queryKey: ['inspection-listings'],
        queryFn: () => listingApi.search({page: 0, size: 50})
    });
    const [listingId, setListingId] = useState('');
    const [locationValue, setLocationValue] = useState('');
    const [note, setNote] = useState('');
    const create = useMutation({
        mutationFn: () => inspectionApi.create({
            listingId,
            inspectionLocation: locationValue,
            customerNote: note || undefined
        }), onSuccess: () => {
            toast.success('Đã gửi yêu cầu kiểm định');
            navigate('/inspections');
        }, onError: showError
    });
    return <section><Header title="Yêu cầu kiểm định"/><p className="muted">Chọn xe đang được đăng bán, không cần nhập
        mã listing.</p>
        <div className="form-grid"><Field label="Xe cần kiểm định"><select value={listingId}
                                                                           onChange={(event) => setListingId(event.target.value)}>
            <option value="">Chọn listing</option>
            {listings.data?.content.map((item) => <option key={item.id}
                                                          value={item.id}>{item.title} · {money(item.price)} · {item.location}</option>)}
        </select></Field><Field label="Địa điểm kiểm định"><input value={locationValue}
                                                                  onChange={(event) => setLocationValue(event.target.value)}
                                                                  placeholder="Ví dụ: Quận 1, TP.HCM"/></Field><Field
            label="Ghi chú cho kiểm định viên"><textarea value={note} onChange={(event) => setNote(event.target.value)}
                                                         placeholder="Tình trạng cần kiểm tra, khung giờ mong muốn…"/></Field>
            <button className="button" onClick={() => create.mutate()}
                    disabled={!listingId || !locationValue || create.isPending}>{create.isPending ? 'Đang gửi…' : 'Gửi yêu cầu'}</button>
        </div>
        {listings.data?.content.length === 0 && <Empty title="Chưa có listing đang hoạt động"
                                                       text="Bạn cần chọn một listing ACTIVE để yêu cầu kiểm định."/>}
    </section>
}

function AdminListings() {
    const client = useQueryClient();
    const listings = useQuery({
        queryKey: ['pending-listings'],
        queryFn: () => adminApi.pendingListings({page: 0, size: 50})
    });
    const moderate = useMutation({
        mutationFn: ({id, approved}: {
            id: Id;
            approved: boolean
        }) => adminApi.moderate(id, {approved, rejectionReason: approved ? undefined : 'Tin chưa đáp ứng quy định.'}),
        onSuccess: () => void client.invalidateQueries({queryKey: ['pending-listings']}),
        onError: showError
    });
    return <section><Header title="Duyệt tin đăng"/>{listings.isLoading ? <GridSkeleton/> :
        <div className="table">{listings.data?.content.map((item) => <div className="table-row" key={item.id}><Link
            to={`/listings/${item.id}`}>{item.title}</Link><span>{item.sellerName}</span>
            <div className="actions">
                <button className="button" onClick={() => moderate.mutate({id: item.id, approved: true})}>Duyệt</button>
                <button className="button ghost" onClick={() => moderate.mutate({id: item.id, approved: false})}>Từ
                    chối
                </button>
            </div>
        </div>)}</div>}</section>
}

function AdminReports() {
    const client = useQueryClient();
    const reports = useQuery({
        queryKey: ['pending-reports'],
        queryFn: () => adminApi.pendingReports({page: 0, size: 50})
    });
    const [selected, setSelected] = useState<Id>();
    const [response, setResponse] = useState('');
    const [hideListing, setHideListing] = useState(false);
    const [suspendUser, setSuspendUser] = useState(false);
    const resolve = useMutation({
        mutationFn: (valid: boolean) => adminApi.resolveReport(selected ?? '', {
            valid,
            adminResponse: response,
            hideListing,
            suspendUser
        }), onSuccess: () => {
            toast.success('Đã xử lý báo cáo');
            setSelected(undefined);
            void client.invalidateQueries({queryKey: ['pending-reports']});
        }, onError: showError
    });
    return <section><Header title="Báo cáo vi phạm"/>{reports.isLoading ? <GridSkeleton/> :
        <div className="table">{reports.data?.content.map((item) => <div className="table-row" key={item.id}>
            <span>{item.reason}<small>{item.description}</small></span><span>{item.status}</span>
            <button className="button ghost" onClick={() => setSelected(item.id)}>Xử lý</button>
        </div>)}</div>}{selected &&
        <div className="form-grid"><Field label="Phản hồi quản trị"><textarea value={response}
                                                                              onChange={(event) => setResponse(event.target.value)}/></Field><label
            className="check"><input type="checkbox" checked={hideListing}
                                     onChange={(event) => setHideListing(event.target.checked)}/>Ẩn listing liên
            quan</label><label className="check"><input type="checkbox" checked={suspendUser}
                                                        onChange={(event) => setSuspendUser(event.target.checked)}/>Tạm
            khóa người dùng</label>
            <div className="actions">
                <button className="button" onClick={() => resolve.mutate(true)}>Xác nhận hợp lệ</button>
                <button className="button ghost" onClick={() => resolve.mutate(false)}>Bác bỏ báo cáo</button>
            </div>
        </div>}</section>
}

function AdminDisputes() {
    const [disputeId, setDisputeId] = useState('');
    const [selectedId, setSelectedId] = useState('');
    const [resolution, setResolution] = useState('');
    const [refundAmount, setRefundAmount] = useState('');
    const [closeAfterResolution, setCloseAfterResolution] = useState(true);
    const dispute = useQuery({
        queryKey: ['admin-dispute', selectedId],
        queryFn: () => disputeApi.get(selectedId),
        enabled: Boolean(selectedId)
    });
    const review = useMutation({
        mutationFn: () => adminApi.reviewDispute(selectedId), onSuccess: () => {
            toast.success('Đã chuyển khiếu nại sang trạng thái xem xét');
            void dispute.refetch();
        }, onError: showError
    });
    const resolve = useMutation({
        mutationFn: () => adminApi.resolveDispute(selectedId, {
            resolution,
            refundAmount: refundAmount ? Number(refundAmount) : undefined,
            closeAfterResolution
        }), onSuccess: () => {
            toast.success('Đã đưa ra phán quyết');
            void dispute.refetch();
        }, onError: showError
    });
    return <section><Header title="Xử lý tranh chấp"/>
        <div className="form-grid"><Field label="Mã khiếu nại"><input value={disputeId}
                                                                      onChange={(event) => setDisputeId(event.target.value)}
                                                                      placeholder="Nhập dispute id"/></Field>
            <button className="button" disabled={!disputeId.trim()} onClick={() => setSelectedId(disputeId.trim())}>Tải
                chi tiết
            </button>
        </div>
        {dispute.isLoading && <GridSkeleton/>}{dispute.data && <>
            <div className="metric"><span>{dispute.data.status}</span><strong>{dispute.data.reason}</strong>
                <p>{dispute.data.description}</p>{dispute.data.resolution &&
                    <p>Kết luận hiện tại: {dispute.data.resolution}</p>}</div>
            <div className="actions">
                <button className="button ghost" disabled={review.isPending} onClick={() => review.mutate()}>Bắt đầu xem
                    xét
                </button>
            </div>
            <h2>Bằng chứng</h2>
            <div className="table">{dispute.data.evidence.map((item) => <a key={item.id} href={assetUrl(item.fileUrl)}
                                                                           target="_blank"
                                                                           rel="noreferrer"><span>{item.evidenceType}</span><span>{item.description ?? 'Tệp bằng chứng'}</span><small>{new Date(item.submittedAt).toLocaleString('vi-VN')}</small></a>)}</div>
            <div className="form-grid workflow"><Field label="Phán quyết"><textarea value={resolution}
                                                                                    onChange={(event) => setResolution(event.target.value)}/></Field><Field
                label="Số tiền hoàn trả"><input type="number" min="0" value={refundAmount}
                                                onChange={(event) => setRefundAmount(event.target.value)}
                                                placeholder="Bỏ trống nếu không hoàn tiền"/></Field><label
                className="check"><input type="checkbox" checked={closeAfterResolution}
                                         onChange={(event) => setCloseAfterResolution(event.target.checked)}/>Đóng khiếu
                nại sau phán quyết</label>
                <button className="button" disabled={!resolution.trim() || resolve.isPending}
                        onClick={() => resolve.mutate()}>Lưu phán quyết
                </button>
            </div>
        </>}</section>
}

function AdminCatalog() {
    const client = useQueryClient();
    const [brandId, setBrandId] = useState('');
    const [brandName, setBrandName] = useState('');
    const [country, setCountry] = useState('');
    const [logoUrl, setLogoUrl] = useState('');
    const [brandActive, setBrandActive] = useState(true);
    const [categoryId, setCategoryId] = useState('');
    const [categoryName, setCategoryName] = useState('');
    const [categoryDescription, setCategoryDescription] = useState('');
    const [categoryActive, setCategoryActive] = useState(true);
    const lookups = useQuery({
        queryKey: ['admin-catalog'],
        queryFn: async () => Promise.all([lookupApi.brands(), lookupApi.categories()])
    });
    const brandItems = [...(lookups.data?.[0] ?? [])].sort((a, b) => a.id - b.id);
    const categoryItems = [...(lookups.data?.[1] ?? [])].sort((a, b) => a.id - b.id);
    const saveBrand = useMutation({
        mutationFn: () => {
            const payload = {name: brandName.trim(), country: country.trim() || undefined, logoUrl: logoUrl.trim() || undefined};
            return brandId ? lookupApi.updateBrand(Number(brandId), payload) : lookupApi.createBrand(payload);
        },
        onSuccess: () => {
            toast.success(brandId ? 'Đã cập nhật hãng xe' : 'Đã thêm hãng xe');
            setBrandId('');
            setBrandName('');
            setCountry('');
            setLogoUrl('');
            setBrandActive(true);
            void client.invalidateQueries({queryKey: ['admin-catalog']});
        },
        onError: showError
    });
    const brandStatus = useMutation({
        mutationFn: () => lookupApi.setBrandStatus(Number(brandId), {active: brandActive}),
        onSuccess: () => {
            toast.success('Đã cập nhật trạng thái hãng xe');
            void client.invalidateQueries({queryKey: ['admin-catalog']});
        },
        onError: showError
    });
    const saveCategory = useMutation({
        mutationFn: () => {
            const payload = {name: categoryName.trim(), description: categoryDescription.trim() || undefined};
            return categoryId ? lookupApi.updateCategory(Number(categoryId), payload) : lookupApi.createCategory(payload);
        }, onSuccess: () => {
            toast.success(categoryId ? 'Đã cập nhật danh mục' : 'Đã thêm danh mục');
            setCategoryId('');
            setCategoryName('');
            setCategoryDescription('');
            setCategoryActive(true);
            void client.invalidateQueries({queryKey: ['admin-catalog']});
        }, onError: showError
    });
    const categoryStatus = useMutation({
        mutationFn: () => lookupApi.setCategoryStatus(Number(categoryId), {active: categoryActive}),
        onSuccess: () => {
            toast.success('Đã cập nhật trạng thái danh mục');
            void client.invalidateQueries({queryKey: ['admin-catalog']});
        },
        onError: showError
    });
    return <section><Header title="Danh mục hệ thống"/>
        <div className="form-grid"><Field label="ID hãng xe"><input type="number" min="1" value={brandId}
                                                                    onChange={(event) => setBrandId(event.target.value)}
                                                                    placeholder="Bỏ trống để tạo mới"/></Field><Field
            label="Tên hãng xe"><input value={brandName}
                                       onChange={(event) => setBrandName(event.target.value)}/></Field><Field
            label="Quốc gia"><input value={country} onChange={(event) => setCountry(event.target.value)}/></Field>
            <Field label="Logo URL"><input value={logoUrl} onChange={(event) => setLogoUrl(event.target.value)}/></Field>
            <label className="check"><input type="checkbox" checked={brandActive}
                                            onChange={(event) => setBrandActive(event.target.checked)}/> Hãng xe đang hoạt động</label>
            <button className="button" disabled={!brandName.trim() || saveBrand.isPending}
                    onClick={() => saveBrand.mutate()}>{brandId ? 'Cập nhật hãng xe' : 'Thêm hãng xe'}
            </button>
            <button className="button ghost" disabled={!brandId || brandStatus.isPending}
                    onClick={() => brandStatus.mutate()}>Cập nhật trạng thái hãng xe
            </button>
        </div>
        <div className="form-grid workflow"><Field label="ID danh mục"><input type="number" min="1" value={categoryId}
                                                                             onChange={(event) => setCategoryId(event.target.value)}
                                                                             placeholder="Bỏ trống để tạo mới"/></Field><Field label="Tên danh mục"><input value={categoryName}
                                               onChange={(event) => setCategoryName(event.target.value)}/></Field><Field
                label="Mô tả danh mục"><input value={categoryDescription}
                                              onChange={(event) => setCategoryDescription(event.target.value)}/></Field>
            <label className="check"><input type="checkbox" checked={categoryActive}
                                            onChange={(event) => setCategoryActive(event.target.checked)}/> Danh mục đang hoạt động</label>
            <button className="button" disabled={!categoryName.trim() || saveCategory.isPending}
                    onClick={() => saveCategory.mutate()}>{categoryId ? 'Cập nhật danh mục' : 'Thêm danh mục'}
            </button>
            <button className="button ghost" disabled={!categoryId || categoryStatus.isPending}
                    onClick={() => categoryStatus.mutate()}>Cập nhật trạng thái danh mục
            </button>
        </div>
        {lookups.isLoading ? <GridSkeleton/> : <div className="catalog-lists">
            <section>
                <Header title={`Hãng xe (${brandItems.length})`}/>
                <div className="table">{brandItems.map((item) => <div className="table-row" key={item.id}>
                    <span>#{item.id}<small>{item.country ?? 'Chưa có quốc gia'}</small></span>
                    <span>{item.name}<small>{item.logoUrl ?? 'Chưa có logo URL'}</small></span>
                    <div className="actions"><span className={item.active ? 'status active' : 'status'}>{item.active ? 'Đang hoạt động' : 'Đã ẩn'}</span><Link className="button ghost" to={`/admin/catalog/brands/${item.id}/edit`}>Sửa</Link></div>
                </div>)}</div>
            </section>
            <section>
                <Header title={`Danh mục (${categoryItems.length})`}/>
                <div className="table">{categoryItems.map((item) => <div className="table-row" key={item.id}>
                    <span>#{item.id}<small>{item.active ? 'Đang hoạt động' : 'Đã ẩn'}</small></span>
                    <span>{item.name}<small>{item.description ?? 'Chưa có mô tả'}</small></span>
                    <div className="actions"><span className={item.active ? 'status active' : 'status'}>{item.active ? 'Đang hoạt động' : 'Đã ẩn'}</span><Link className="button ghost" to={`/admin/catalog/categories/${item.id}/edit`}>Sửa</Link></div>
                </div>)}</div>
            </section>
        </div>}</section>
}

function AdminBrandEdit() {
    const {id = ''} = useParams();
    const navigate = useNavigate();
    const brands = useQuery({queryKey: ['admin-catalog-brands'], queryFn: lookupApi.brands});
    const item = brands.data?.find((brand) => brand.id === Number(id));
    const [name, setName] = useState('');
    const [country, setCountry] = useState('');
    const [logoUrl, setLogoUrl] = useState('');
    const [active, setActive] = useState(true);
    useEffect(() => {
        if (item) {
            setName(item.name);
            setCountry(item.country ?? '');
            setLogoUrl(item.logoUrl ?? '');
            setActive(item.active);
        }
    }, [item]);
    const save = useMutation({
        mutationFn: () => lookupApi.updateBrand(Number(id), {name: name.trim(), country: country.trim() || undefined, logoUrl: logoUrl.trim() || undefined}),
        onSuccess: () => {
            toast.success('Đã cập nhật hãng xe');
            navigate('/admin/catalog');
        },
        onError: showError
    });
    const status = useMutation({
        mutationFn: () => lookupApi.setBrandStatus(Number(id), {active}),
        onSuccess: () => toast.success('Đã cập nhật trạng thái hãng xe'),
        onError: showError
    });
    if (brands.isLoading) return <GridSkeleton/>;
    if (!item) return <Retry retry={brands.refetch}/>;
    return <section><Header title={`Sửa hãng xe #${id}`} action={<Link className="button ghost" to="/admin/catalog">Quay lại</Link>}/><div className="form-grid"><Field label="Tên hãng xe"><input value={name} onChange={(event) => setName(event.target.value)}/></Field><Field label="Quốc gia"><input value={country} onChange={(event) => setCountry(event.target.value)}/></Field><Field label="Logo URL"><input value={logoUrl} onChange={(event) => setLogoUrl(event.target.value)}/></Field><label className="check"><input type="checkbox" checked={active} onChange={(event) => setActive(event.target.checked)}/> Hãng xe đang hoạt động</label><button className="button" disabled={!name.trim() || save.isPending} onClick={() => save.mutate()}>Lưu thông tin</button><button className="button ghost" disabled={status.isPending} onClick={() => status.mutate()}>Lưu trạng thái</button></div></section>
}

function AdminCategoryEdit() {
    const {id = ''} = useParams();
    const navigate = useNavigate();
    const categories = useQuery({queryKey: ['admin-catalog-categories'], queryFn: lookupApi.categories});
    const item = categories.data?.find((category) => category.id === Number(id));
    const [name, setName] = useState('');
    const [description, setDescription] = useState('');
    const [active, setActive] = useState(true);
    useEffect(() => {
        if (item) {
            setName(item.name);
            setDescription(item.description ?? '');
            setActive(item.active);
        }
    }, [item]);
    const save = useMutation({
        mutationFn: () => lookupApi.updateCategory(Number(id), {name: name.trim(), description: description.trim() || undefined}),
        onSuccess: () => {
            toast.success('Đã cập nhật danh mục');
            navigate('/admin/catalog');
        },
        onError: showError
    });
    const status = useMutation({
        mutationFn: () => lookupApi.setCategoryStatus(Number(id), {active}),
        onSuccess: () => toast.success('Đã cập nhật trạng thái danh mục'),
        onError: showError
    });
    if (categories.isLoading) return <GridSkeleton/>;
    if (!item) return <Retry retry={categories.refetch}/>;
    return <section><Header title={`Sửa danh mục #${id}`} action={<Link className="button ghost" to="/admin/catalog">Quay lại</Link>}/><div className="form-grid"><Field label="Tên danh mục"><input value={name} onChange={(event) => setName(event.target.value)}/></Field><Field label="Mô tả"><input value={description} onChange={(event) => setDescription(event.target.value)}/></Field><label className="check"><input type="checkbox" checked={active} onChange={(event) => setActive(event.target.checked)}/> Danh mục đang hoạt động</label><button className="button" disabled={!name.trim() || save.isPending} onClick={() => save.mutate()}>Lưu thông tin</button><button className="button ghost" disabled={status.isPending} onClick={() => status.mutate()}>Lưu trạng thái</button></div></section>
}

function AdminDashboard() {
    const data = useQuery({queryKey: ['admin-dashboard'], queryFn: adminApi.dashboard});
    return <section><Header title="Bảng điều khiển quản trị"/>{data.isLoading ? <GridSkeleton/> :
        <div className="metrics">{Object.entries(data.data ?? {}).map(([key, value]) => <div className="metric"
                                                                                             key={key}>
            <span>{key}</span><strong>{value}</strong></div>)}</div>}</section>
}

function Notifications() {
    const client = useQueryClient();
    const data = useQuery({queryKey: ['notifications'], queryFn: () => notificationApi.mine({page: 0, size: 50})});
    const read = useMutation({
        mutationFn: notificationApi.read,
        onSuccess: () => void client.invalidateQueries({queryKey: ['notifications']})
    });
    return <section><Header title="Thông báo"/>{data.isLoading ? <GridSkeleton/> :
        <div className="table">{data.data?.content.map((item) => <button key={item.id}
                                                                         className={!item.read ? 'unread' : ''}
                                                                         onClick={() => read.mutate(item.id)}>
            <b>{item.title}</b><span>{item.content}</span><small>{new Date(item.createdAt).toLocaleString('vi-VN')}</small>
        </button>)}</div>}</section>
}

function Review() {
    const orderId = new URLSearchParams(location.search).get('orderId') ?? '';
    const [rating, setRating] = useState(5);
    const [comment, setComment] = useState('');
    const mutation = useMutation({
        mutationFn: () => reviewApi.create({orderId, rating, comment}),
        onSuccess: () => toast.success('Cảm ơn đánh giá của bạn'),
        onError: showError
    });
    return <section><Header title="Đánh giá người bán"/>
        <div className="form-grid"><Field label="Số sao"><select value={rating}
                                                                 onChange={(event) => setRating(Number(event.target.value))}>{[1, 2, 3, 4, 5].map((value) =>
            <option key={value} value={value}>{value}</option>)}</select></Field><Field label="Nhận xét"><textarea
            value={comment} onChange={(event) => setComment(event.target.value)}/></Field>
            <button className="button" disabled={!orderId} onClick={() => mutation.mutate()}>Gửi đánh giá</button>
        </div>
    </section>
}

function Report() {
    const listingId = new URLSearchParams(location.search).get('listingId') ?? undefined;
    const [reason, setReason] = useState('');
    const [description, setDescription] = useState('');
    const mutation = useMutation({
        mutationFn: () => violationApi.create({
            targetListingId: listingId,
            reason,
            description
        }), onSuccess: () => toast.success('Đã gửi báo cáo'), onError: showError
    });
    return <section><Header title="Báo cáo vi phạm"/>
        <div className="form-grid"><Field label="Lý do"><input value={reason}
                                                               onChange={(event) => setReason(event.target.value)}/></Field><Field
            label="Mô tả"><textarea value={description}
                                    onChange={(event) => setDescription(event.target.value)}/></Field>
            <button className="button" disabled={!listingId || !reason || !description}
                    onClick={() => mutation.mutate()}>Gửi báo cáo
            </button>
        </div>
    </section>
}

function Dispute() {
    const navigate = useNavigate();
    const params = new URLSearchParams(location.search);
    const orderId = params.get('orderId') ?? '';
    const disputeId = params.get('id') ?? '';
    const [reason, setReason] = useState('');
    const [description, setDescription] = useState('');
    const [evidenceDescription, setEvidenceDescription] = useState('');
    const [evidenceFile, setEvidenceFile] = useState<File>();
    const dispute = useQuery({
        queryKey: ['dispute', disputeId],
        queryFn: () => disputeApi.get(disputeId),
        enabled: Boolean(disputeId)
    });
    const open = useMutation({
        mutationFn: () => disputeApi.open({orderId, reason, description}), onSuccess: (item) => {
            toast.success('Đã mở khiếu nại');
            navigate(`/disputes/new?id=${item.id}`);
        }, onError: showError
    });
    const evidence = useMutation({
        mutationFn: async () => {
            if (!evidenceFile) throw new Error('Vui lòng chọn tệp bằng chứng.');
            const upload = await fileApi.upload(evidenceFile);
            return disputeApi.addEvidence(disputeId, {
                evidenceType: evidenceFile.type === 'application/pdf' ? 'DOCUMENT' : 'IMAGE',
                description: evidenceDescription,
                fileUrl: upload.url
            });
        }, onSuccess: () => {
            toast.success('Đã thêm bằng chứng');
            void dispute.refetch();
            setEvidenceFile(undefined);
        }, onError: showError
    });
    if (!disputeId) return <section><Header title="Mở khiếu nại"/>
        <div className="form-grid"><Field label="Lý do"><input value={reason}
                                                               onChange={(event) => setReason(event.target.value)}/></Field><Field
            label="Mô tả"><textarea value={description}
                                    onChange={(event) => setDescription(event.target.value)}/></Field>
            <button className="button" disabled={!orderId || !reason || !description} onClick={() => open.mutate()}>Mở
                khiếu nại
            </button>
        </div>
    </section>;
    return <section><Header title="Chi tiết khiếu nại"/>{dispute.data && <>
        <div className="metric"><span>{dispute.data.status}</span><strong>{dispute.data.reason}</strong>
            <p>{dispute.data.description}</p>{dispute.data.resolution && <p>Kết luận: {dispute.data.resolution}</p>}
        </div>
        <h2>Bằng chứng</h2>
        <div className="table">{dispute.data.evidence.map((item) => <a key={item.id} href={item.fileUrl} target="_blank"
                                                                       rel="noreferrer">{item.evidenceType} · {item.description ?? 'Tệp bằng chứng'}</a>)}</div>
    </>}
        <div className="form-grid"><Field label="Mô tả bằng chứng"><input value={evidenceDescription}
                                                                          onChange={(event) => setEvidenceDescription(event.target.value)}/></Field><Field
            label="Tệp bằng chứng"><input type="file" accept="image/*,video/mp4,application/pdf"
                                          onChange={(event) => setEvidenceFile(event.target.files?.[0])}/></Field>
            <button className="button" disabled={!evidenceFile || evidence.isPending}
                    onClick={() => evidence.mutate()}>Tải bằng chứng lên
            </button>
        </div>
    </section>
}

function Profile() {
    const user = useSession((state) => state.user);
    return <section><Header title="Hồ sơ cá nhân"/>
        <div className="metric"><span>{roleName[user?.role ?? 'BUYER']}</span><strong>{user?.fullName}</strong>
            <p>{user?.email}</p></div>
    </section>
}

function OrderTable({page}: { page?: PageResponse<Order> }) {
    return <div className="table">{page?.content.map((item) => <Link key={item.id}
                                                                     to={`/orders/${item.id}`}><span>{item.orderCode}</span><span>{item.listingTitle}</span><b>{item.status}</b></Link>)}</div>
}

function Field({label, children, error}: { label: string; children: React.ReactNode; error?: string }) {
    return <label><span>{label}</span>{children}{error && <small className="error">{error}</small>}</label>
}

function Header({title, action}: { title: string; action?: React.ReactNode }) {
    return <div className="section-head"><h1>{title}</h1>{action}</div>
}

function Info({label, value}: { label: string; value: string }) {
    return <div>
        <dt>{label}</dt>
        <dd>{value}</dd>
    </div>
}

function Empty({title, text}: { title: string; text: string }) {
    return <div className="empty"><ShieldCheck size={36}/><h3>{title}</h3><p>{text}</p></div>
}

function Retry({retry}: { retry: () => void }) {
    return <div className="empty"><h3>Không thể tải dữ liệu</h3>
        <button className="button" onClick={retry}>Thử lại</button>
    </div>
}

function GridSkeleton() {
    return <div className="grid">{[1, 2, 3].map((value) => <div className="skeleton" key={value}/>)}</div>
}

function showError(error: unknown) {
    toast.error(errorMessage(error));
}

function objectId(value: unknown): string | undefined {
    return typeof value === 'object' && value !== null && 'id' in value && typeof value.id === 'string' ? value.id : undefined;
}

function objectText(value: unknown, key: string): string {
    return typeof value === 'object' && value !== null && key in value && typeof value[key as keyof typeof value] === 'string' ? String(value[key as keyof typeof value]) : '';
}

export default function App() {
    return <Shell><Routes><Route path="/" element={<Home/>}/><Route path="/login" element={<Auth/>}/><Route
        path="/register" element={<Auth register/>}/><Route path="/listings/:id" element={<ListingDetail/>}/><Route
        path="/listings/:id/edit" element={<Guard allow={['SELLER']}><ListingEdit/></Guard>}/><Route
        path="/listings/new" element={<Guard allow={['SELLER']}><ListingForm/></Guard>}/><Route path="/wishlist"
                                                                                                element={<Guard
                                                                                                    allow={['BUYER']}><Wishlist/></Guard>}/><Route
        path="/orders" element={<Guard><Orders/></Guard>}/><Route path="/orders/:id"
                                                                  element={<Guard><OrderDetail/></Guard>}/><Route
        path="/checkout" element={<Guard allow={['BUYER']}><Checkout/></Guard>}/><Route path="/payment" element={<Guard
        allow={['BUYER']}><Payment/></Guard>}/><Route path="/chat" element={<Guard><Chat/></Guard>}/><Route
        path="/inspections" element={<Guard><Inspections/></Guard>}/><Route path="/inspections/new"
                                                                            element={<Guard allow={['BUYER', 'SELLER']}><InspectionRequest/></Guard>}/><Route
        path="/inspections/available" element={<Guard allow={['INSPECTOR']}><Inspections available/></Guard>}/><Route
        path="/seller" element={<Guard allow={['SELLER']}><MyListings/></Guard>}/><Route path="/seller/listings"
                                                                                         element={<Guard
                                                                                             allow={['SELLER']}><MyListings/></Guard>}/><Route
        path="/admin" element={<Guard allow={['ADMIN']}><AdminDashboard/></Guard>}/><Route path="/admin/listings"
                                                                                           element={<Guard
                                                                                               allow={['ADMIN']}><AdminListings/></Guard>}/><Route
        path="/admin/reports" element={<Guard allow={['ADMIN']}><AdminReports/></Guard>}/><Route path="/admin/disputes"
                                                                                                 element={<Guard
                                                                                                     allow={['ADMIN']}><AdminDisputes/></Guard>}/><Route
        path="/admin/catalog" element={<Guard allow={['ADMIN']}><AdminCatalog/></Guard>}/><Route
        path="/admin/catalog/brands/:id/edit" element={<Guard allow={['ADMIN']}><AdminBrandEdit/></Guard>}/><Route
        path="/admin/catalog/categories/:id/edit" element={<Guard allow={['ADMIN']}><AdminCategoryEdit/></Guard>}/><Route path="/notifications"
                                                                                                 element={
                                                                                                     <Guard><Notifications/></Guard>}/><Route
        path="/profile" element={<Guard><Profile/></Guard>}/><Route path="/review" element={<Guard
        allow={['BUYER']}><Review/></Guard>}/><Route path="/report" element={<Guard><Report/></Guard>}/><Route
        path="/disputes/new" element={<Guard><Dispute/></Guard>}/><Route path="/403"
                                                                         element={<Empty title="403 · Không có quyền"
                                                                                         text="Tài khoản hiện tại không có quyền truy cập khu vực này."/>}/><Route
        path="*" element={<Empty title="404 · Không tìm thấy" text="Đường dẫn không tồn tại."/>}/></Routes></Shell>
}

function Wishlist() {
    const client = useQueryClient();
    const data = useQuery({queryKey: ['wishlist'], queryFn: wishlistApi.mine});
    const remove = useMutation({
        mutationFn: wishlistApi.remove, onSuccess: () => {
            toast.success('Đã xóa khỏi yêu thích');
            void client.invalidateQueries({queryKey: ['wishlist']});
        }, onError: showError
    });
    return <section><Header title="Tin yêu thích"/>{data.isLoading ? <GridSkeleton/> :
        <div className="grid">{data.data?.map((item) => <div key={item.id}><ListingCard listing={item}/>
            <div className="actions">
                <button className="button ghost" onClick={() => remove.mutate(item.id)} disabled={remove.isPending}>Xóa
                    khỏi yêu thích
                </button>
            </div>
        </div>)}</div>}{data.data?.length === 0 &&
        <Empty title="Chưa có tin yêu thích" text="Các tin đã lưu sẽ xuất hiện tại đây."/>}</section>
}
