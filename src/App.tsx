import React, { useState } from 'react';
import { ActiveView, Bike, ListingDraft, InspectionItem, SystemActivity, Order } from './types';
import {
  INITIAL_BIKES,
  INITIAL_INSPECTIONS,
  INITIAL_ACTIVITIES,
  INITIAL_KPIs,
  INITIAL_DRAFTS,
  INITIAL_ORDERS,
} from './data';

import Header from './components/layout/Header';
import Footer from './components/layout/Footer';
import MarketplaceView from './components/marketplace/MarketplaceView';
import CreateListingView from './components/marketplace/CreateListingView';
import InspectionQueueView from './components/inspection/InspectionQueueView';
import AdminOverviewView from './components/admin/AdminOverviewView';
import AuthView from './components/auth/AuthView';
import SellerDashboardView from './components/seller/SellerDashboardView';
import ProductDetailView from './components/marketplace/ProductDetailView';
import TransactionTrackerView from './components/transactions/TransactionTrackerView';
import TransactionCompleteView from './components/transactions/TransactionCompleteView';
import ProfileView from './components/profile/ProfileView';
import OrdersView from './components/orders/OrdersView';
import MyListingsView from './components/seller/MyListingsView';
import InspectionHistoryView from './components/inspection/InspectionHistoryView';
import UsersView from './components/admin/UsersView';
import ListingsView from './components/admin/ListingsView';
import ReportsView from './components/admin/ReportsView';

import { AnimatePresence, motion } from 'motion/react';

export default function App() {
  // Session tracking state params
  const [currentView, setView] = useState<ActiveView>('marketplace');
  const [userRole, setUserRole] = useState<'buyer' | 'seller' | 'inspector' | 'admin'>('seller');
  
  // Storage lists (backed by RAM, starts with pre-populated datasets matching UI previews)
  const [bikes, setBikes] = useState<Bike[]>(INITIAL_BIKES);
  const [inspections, setInspections] = useState<InspectionItem[]>(INITIAL_INSPECTIONS);
  const [activities, setActivities] = useState<SystemActivity[]>(INITIAL_ACTIVITIES);
  const [drafts, setDrafts] = useState<ListingDraft[]>(INITIAL_DRAFTS);
  const [orders, setOrders] = useState<Order[]>(INITIAL_ORDERS);

  // Selected entities for drilldown details
  const [selectedBike, setSelectedBike] = useState<Bike>(INITIAL_BIKES[0]);

  // Actions transitions
  const handleAddBike = (newBike: Bike) => {
    // Add real bike to state listings
    setBikes((prev) => [newBike, ...prev]);

    // Create system audit trailing action in admin feed
    const newActivity: SystemActivity = {
      id: `act-${Date.now()}`,
      userName: 'Marco Bianchi',
      userAvatar: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=100',
      action: 'Submitted lab request for',
      targetItem: newBike.name,
      status: 'Pending',
      time: 'Just now',
    };
    setActivities((prev) => [newActivity, ...prev]);

    // Add to inspections lab queue
    const newInspection: InspectionItem = {
      id: `insp-${Date.now()}`,
      bikeModel: newBike.name,
      brand: newBike.brand,
      seller: 'Marco Bianchi',
      dateSubmitted: 'June 07, 2026',
      status: 'Pending',
      thumbnail: newBike.image,
    };
    setInspections((prev) => [newInspection, ...prev]);

    // Direct user to check updated inspections list
    setView('inspection-workflow');
  };

  const handleReviewItem = (item: InspectionItem) => {
    // Simulate inspector completing an evaluation check
    if (item.status === 'Pending' || item.status === 'In Progress') {
      setInspections((prev) =>
        prev.map((it) => (it.id === item.id ? { ...it, status: 'Completed' } : it))
      );
      
      // Update system logger
      const completedActivity: SystemActivity = {
        id: `act-${Date.now()}`,
        userName: 'Liam G. (Inspector)',
        userAvatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=100',
        action: 'Completed laboratory audit',
        targetItem: item.bikeModel,
        status: 'Approved',
        time: 'Just now',
      };
      setActivities((prev) => [completedActivity, ...prev]);

      // If the inspected bike matches any bike profile in store, activate it!
      setBikes((prev) =>
        prev.map((bk) => (bk.name === item.bikeModel ? { ...bk, isVerified: true } : bk))
      );

      alert(`Inspection complete! "${item.bikeModel}" has been laboratory-certified and published with a Passed tag.`);
    } else {
      alert(`This cycle (${item.bikeModel}) has already concluded its diagnostic checks.`);
    }
  };

  const handleAdminActionComplete = (activityId: string, status: 'Approved' | 'Rejected') => {
    setActivities((prev) =>
      prev.map((act) => (act.id === activityId ? { ...act, status } : act))
    );
  };

  const handleLoginSuccess = (role: 'buyer' | 'seller' | 'inspector' | 'admin') => {
    setUserRole(role);
    if (role === 'seller') setView('seller-dashboard');
    else if (role === 'inspector') setView('inspection-workflow');
    else if (role === 'admin') setView('system-overview');
    else setView('marketplace');
  };

  const handleLogout = () => {
    setUserRole('buyer');
    setView('login');
  };

  const handleEditDraft = (draft: ListingDraft) => {
    // Resume a creation by populating default states inside Post form
    setView('create-listing');
  };

  const handleDeleteDraft = (draftId: string) => {
    setDrafts((prev) => prev.filter((df) => df.id !== draftId));
  };

  const handleSelectBike = (bike: Bike) => {
    setSelectedBike(bike);
    setView('product-detail');
    // Scroll smoothly to header layout
    window.scrollTo({ top: 0, behavior: 'instant' });
  };

  const handleBuyNow = (bike: Bike) => {
    // Generate new active client order dynamically on clicking Buy
    const newOrderId = `VT-${Math.floor(10000 + Math.random() * 90000)}`;
    const newOrder: Order = {
      orderId: newOrderId,
      bike: bike,
      date: 'June 07, 2026',
      status: 'Final Inspection',
      shippingAddress: {
        name: 'John Fletcher',
        street: '42 Richmond Terrace',
        city: 'London SW1A 2LL',
        zip: 'SW1A 2LL',
      },
      paymentSummary: {
        subtotal: bike.price,
        protectionFee: 150,
        shipping: 200,
        tax: Math.round(bike.price * 0.1),
        total: Math.round(bike.price + 150 + 200 + bike.price * 0.1),
      },
    };

    setOrders([newOrder, ...orders]);
    setView('transaction-tracker');
  };

  return (
    <div className="flex flex-col min-h-screen bg-slate-50 relative selection:bg-orange-500 selection:text-white">
      
      {/* 1. Header component containing logo and dev drawer */}
      <Header
        currentView={currentView}
        setView={setView}
        userRole={userRole}
        setUserRole={setUserRole}
        onLogout={handleLogout}
      />

      {/* 2. Main interactive viewing portals */}
      <main className="flex-grow">
        <AnimatePresence mode="wait">
          <motion.div
            key={currentView}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -10 }}
            transition={{ duration: 0.35, ease: 'easeInOut' }}
          >
            {/* VIEW 1: Home/Marketplace */}
            {currentView === 'marketplace' && (
              <MarketplaceView
                bikes={bikes}
                onSelectBike={handleSelectBike}
                onNavigateToSell={() => setView('create-listing')}
              />
            )}

            {/* VIEW 2: Create Listing Form */}
            {currentView === 'create-listing' && (
              <CreateListingView
                onAddBike={handleAddBike}
                onNavigateToDrafts={() => setView('seller-dashboard')}
              />
            )}

            {/* VIEW 3: Detailed Mechanical Inspection Queue */}
            {currentView === 'inspection-workflow' && (
              <InspectionQueueView
                queue={inspections}
                onReviewItem={handleReviewItem}
              />
            )}

            {/* VIEW 4: Administrator Overview Dashboard */}
            {currentView === 'system-overview' && (
              <AdminOverviewView
                kpis={INITIAL_KPIs}
                activities={activities}
                onActionComplete={handleAdminActionComplete}
              />
            )}

            {/* VIEW 5 & 10: Secure Sign In & Account Creation */}
            {(currentView === 'login' || currentView === 'register') && (
              <AuthView
                initialTab={currentView === 'register' ? 'register' : 'login'}
                onLoginSuccess={handleLoginSuccess}
              />
            )}

            {/* VIEW 6: Seller Track Dashboard */}
            {currentView === 'seller-dashboard' && (
              <SellerDashboardView
                bikes={bikes.filter((b) => b.sellerName === 'Marco Bianchi')}
                drafts={drafts}
                onSelectBike={handleSelectBike}
                onEditDraft={handleEditDraft}
                onDeleteDraft={handleDeleteDraft}
                onNavigateToPost={() => setView('create-listing')}
              />
            )}

            {/* VIEW: Profile */}
            {currentView === 'profile' && (
              <ProfileView userRole={userRole} />
            )}

            {/* VIEW: Orders */}
            {currentView === 'orders' && (
              <OrdersView orders={orders} />
            )}

            {/* VIEW: My Listings (seller) */}
            {currentView === 'my-listings' && (
              <MyListingsView bikes={bikes.filter((b) => b.sellerName === 'Marco Bianchi')} />
            )}

            {/* VIEW: Inspection History */}
            {currentView === 'inspection-history' && (
              <InspectionHistoryView inspections={inspections} />
            )}

            {/* VIEW: Admin - Users / Listings / Reports */}
            {currentView === 'users' && (
              <UsersView activities={activities} />
            )}
            {currentView === 'listings' && (
              <ListingsView bikes={bikes} />
            )}
            {currentView === 'reports' && (
              <ReportsView activities={activities} />
            )}

            {/* VIEW 7: Product Specification Sheet */}
            {currentView === 'product-detail' && (
              <ProductDetailView
                bike={selectedBike}
                onGoBack={() => setView('marketplace')}
                onBuyNow={handleBuyNow}
              />
            )}

            {/* VIEW 8: Shipping Steps Timeline */}
            {currentView === 'transaction-tracker' && (
              <TransactionTrackerView
                order={orders[0] || INITIAL_ORDERS[0]}
                onNavigateToFeedback={() => setView('transaction-complete')}
              />
            )}

            {/* VIEW 9: Checkout Rating & Feedbacks */}
            {currentView === 'transaction-complete' && (
              <TransactionCompleteView
                onReturnToHome={() => setView('marketplace')}
              />
            )}
          </motion.div>
        </AnimatePresence>
      </main>

      {/* 3. Global footer */}
      <Footer />
      
    </div>
  );
}
